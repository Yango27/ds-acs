package baseNoStates.requests;

import baseNoStates.DirectoryDoors;
import baseNoStates.DirectoryUsers;
import baseNoStates.Door;
import baseNoStates.users.User;
import baseNoStates.users.UserGroup;
import java.time.LocalDateTime;
import java.util.ArrayList;
import org.json.JSONArray;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// RequestReader is used when the objective of the request is a single door
// when we call the process method, it will see first if it's authorized
// then it will pass the arguments to the door to process the request
public class RequestReader implements Request {
  private static final Logger logger = LoggerFactory.getLogger(RequestReader.class);
  private final String credential; // who
  private final String action; // what
  private final LocalDateTime now; // when
  private final String doorId; // where
  private String userName;
  private boolean authorized;
  private final ArrayList<String> reasons; // why not authorized
  private String doorStateName;
  private boolean doorClosed;
  // why the door couldn't do the action because of its state (propped, not closed...),
  // null if it was done. Different from reasons, that are about authorization
  private String actionError;
  private String actionErrorLevel; // "serious" or "minor", null if it was done

  public RequestReader(String credential, String action, LocalDateTime now, String doorId) {
    this.credential = credential;
    this.action = action;
    this.doorId = doorId;
    reasons = new ArrayList<>();
    this.now = now;
  }

  public void setDoorStateName(String name) {
    doorStateName = name;
  }

  public String getAction() {
    return action;
  }

  public boolean isAuthorized() {
    return authorized;
  }

  public void setActionError(String actionError, String actionErrorLevel) {
    this.actionError = actionError;
    this.actionErrorLevel = actionErrorLevel;
  }

  public void addReason(String reason) {
    reasons.add(reason);
  }

  @Override
  public String toString() {
    if (userName == null) {
      userName = "unknown";
    }
    return "Request{"
        + "credential="
        + credential
        + ", userName="
        + userName
        + ", action="
        + action
        + ", now="
        + now
        + ", doorID="
        + doorId
        + ", closed="
        + doorClosed
        + ", authorized="
        + authorized
        + ", reasons="
        + reasons
        + ", actionError="
        + actionError
        + ", actionErrorLevel="
        + actionErrorLevel
        + "}";
  }

  public JSONObject answerToJson() {
    JSONObject json = new JSONObject();
    json.put("authorized", authorized);
    json.put("action", action);
    json.put("doorId", doorId);
    json.put("closed", doorClosed);
    json.put("state", doorStateName);
    json.put("reasons", new JSONArray(reasons));
    // done = authorized and the door could do it. If not done, the reason is in
    // reasons (not authorized) or in actionError (not possible in the current door state)
    json.put("done", authorized && actionError == null);
    json.put("actionError", actionError == null ? JSONObject.NULL : actionError);
    json.put("actionErrorLevel", actionErrorLevel == null ? JSONObject.NULL : actionErrorLevel);
    return json;
  }

  // see if the request is authorized and put this into the request, then send it to the door.
  // if authorized, perform the action.
  public void process() {
    DirectoryUsers directoryUsers = DirectoryUsers.getInstance();
    DirectoryDoors directoryDoors = DirectoryDoors.getInstance();
    User user = directoryUsers.findUserByCredential(credential);
    Door door = directoryDoors.findDoorById(doorId);
    assert door != null : "door " + doorId + " not found";
    authorize(user, door, action, now);
    // this sets the boolean authorize attribute of the request
    door.processRequest(this);
    // even if not authorized we process the request, so that if desired we could log all
    // the requests made to the server as part of processing the request
    doorClosed = door.isClosed();
  }

  // if the request is authorized it will be reflected on the RequestReader object,
  // also, this method adds the reason of why a request is not authorized (if there is)
  private void authorize(User user, Door door, String action, LocalDateTime now) {
    if (user == null) {
      authorized = false;
      addReason("user doesn't exists");
      logger.warn("Unknown credential {}", credential);
    } else {
      userName = user.getName();
      DirectoryUsers directoryUsers = DirectoryUsers.getInstance();
      UserGroup userGroup = directoryUsers.userGroups.get(0); // init with the blank group
      // look for which userGroup is our user in
      for (UserGroup g : directoryUsers.userGroups) {
        if (g.isUserInGroup(user)) {
          userGroup = g;
        }
      }
      // we checked the three conditions for a request to be valid,
      // it has to be done in the correct moment, in the correct place,
      // and a valid action
      boolean timeValid = userGroup.canSendRequests(now);
      boolean areaValid = userGroup.canBeInSpace(door.getId());
      boolean actionValid = userGroup.canDoAction(action);

      // if something is not valid we add it to the reasons, in order to know
      // why that request is not valid
      if (!timeValid) {
        reasons.add(new String("Time is not Valid"));
      }
      if (!areaValid) {
        reasons.add(new String("Area is not Valid"));
      }
      if (!actionValid) {
        reasons.add(new String("Action is not Valid"));
      }
      authorized = timeValid && areaValid && actionValid;
      logger.debug("User {} {} door {} at {}: authorized {}, reasons {}",
          userName, action, door.getId(), now, authorized, reasons);
    }
  }
}

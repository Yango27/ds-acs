package baseNoStates;

import baseNoStates.areas.Area;
import baseNoStates.doorstates.DoorState;
import baseNoStates.doorstates.Unlocked;
import baseNoStates.requests.RequestReader;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// Door, a class that represents a single door, and stores their id, if they are closed, and a
// state, it is used to process a request, this request is basically to do an action to the door
public class Door {
  private final String id;
  private boolean closed; // physically
  private DoorState doorState;
  private String actionError; // why the last action couldn't be done, null if it was done
  private String actionErrorLevel; // DoorState.SERIOUS or DoorState.MINOR, null if it was done
  // the two areas that the door connects, set by DirectoryAreas once the areas exist. They are
  // only used to tell the user interface where the door is ("exterior <-> parking")
  private Area fromArea;
  private Area toArea;
  private static final Logger logger = LoggerFactory.getLogger(Door.class);

  public Door(String id) {
    this.id = id;
    closed = true;
    this.doorState = new Unlocked(this);
  }

  // RequestReader calls for the Door processRequest
  public void processRequest(RequestReader request) {
    // it is the Door that process the request because the door has and knows
    // its state, and if it's closed or open
    if (request.isAuthorized()) {
      String action = request.getAction();
      actionError = null; // reset, the state will set them if it can't do the action
      actionErrorLevel = null;
      doAction(action);
      request.setActionError(actionError, actionErrorLevel); // null if the action was done
      logger.info("Authorized");
    } else {
      logger.warn("Not authorized");
    }
    request.setDoorStateName(getStateName());
  }

  // given an action, sets the state of the door
  private void doAction(String action) {
    switch (action) {
      case Actions.OPEN:
        doorState.open();
        break;
      case Actions.CLOSE:
        doorState.close();
        break;
      case Actions.LOCK:
        doorState.lock();
        break;
      case Actions.UNLOCK:
        doorState.unlock();
        break;
      case Actions.UNLOCK_SHORTLY:
        doorState.unlockShortly();
        break;
      default:
        assert false : "Unknown action " + action;
        System.exit(-1);
    }
  }

  // used by the door states (DoorState.refuse / refuseMinor) when they can't do an action
  public void setActionError(String actionError, String actionErrorLevel) {
    this.actionError = actionError;
    this.actionErrorLevel = actionErrorLevel;
  }

  //used for setting the area that this door acces to and where it comes from
  //(it is basically hardcoded)
  public void setFromTo(Area fromArea, Area toArea) {
    this.fromArea = fromArea;
    this.toArea = toArea;
  }

  public Area getFromArea() {
    return fromArea;
  }

  public Area getToArea() {
    return toArea;
  }

  public void setState(DoorState doorState) {
    this.doorState = doorState;
  }

  public boolean isClosed() {
    return closed;
  }

  public void setClosed(boolean closed) {
    this.closed = closed;
  }

  public String getId() {
    return id;
  }

  public String getStateName() {
    return doorState.returnState();
  }

  @Override
  public String toString() {
    return "Door{"
        + ", id='"
        + id
        + '\''
        + ", closed="
        + closed
        + ", state="
        + getStateName()
        + "}";
  }

  //shows id, state, if it's closed, and the spaces it comes from and it
  //gets access to
  public JSONObject toJson() {
    JSONObject json = new JSONObject();
    json.put("id", id);
    json.put("state", getStateName());
    json.put("closed", closed);
    if (fromArea != null && toArea != null) {
      json.put("from", fromArea.getId());
      json.put("to", toArea.getId());
    }
    return json;
  }
}

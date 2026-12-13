package baseNoStates.requests;

import baseNoStates.Actions;
import baseNoStates.DirectoryAreas;
import baseNoStates.Door;
import baseNoStates.areas.Area;
import baseNoStates.visitor.GetDoorsGivingAccess;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Set;
import org.json.JSONArray;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// RequestArea is used when the request is related to an Area of the building
// when we call the process method, we will transform the requestArea object to
// a group of RequestReader objects, one for each door involved
public class RequestArea implements Request {
  private final String credential;
  private final String action;
  private final String areaId;
  private final LocalDateTime now;
  private ArrayList<RequestReader> requests = new ArrayList<>();
  // ids of the doors of the area to act on, null to act on all of them. The user interface
  // lets the user leave out some doors of the area
  private final Set<String> selectedDoors;
  private static final Logger logger = LoggerFactory.getLogger(RequestArea.class);

  public RequestArea(String credential, String action, LocalDateTime now, String areaId) {
    this(credential, action, now, areaId, null); // all the doors of the area
  }

  public RequestArea(String credential, String action, LocalDateTime now, String areaId,
                     Set<String> selectedDoors) {
    this.selectedDoors = selectedDoors;
    this.credential = credential;
    this.areaId = areaId;
    assert action.equals(Actions.LOCK) || action.equals(Actions.UNLOCK)
        : "invalid action " + action + " for an area request";
    this.action = action;
    this.now = now;
  }

  public String getAction() {
    return action;
  }

  @Override
  public JSONObject answerToJson() {
    JSONObject json = new JSONObject();
    json.put("action", action);
    json.put("areaId", areaId);
    JSONArray jsonRequests = new JSONArray();
    for (RequestReader rd : requests) {
      jsonRequests.put(rd.answerToJson());
    }
    json.put("requestsDoors", jsonRequests);
    json.put("requestsArea", new JSONArray(requests));
    return json;
  }

  @Override
  public String toString() {
    String requestsDoorsStr;
    if (requests.size() == 0) {
      requestsDoorsStr = "";
    } else {
      requestsDoorsStr = requests.toString();
    }
    return "Request{"
        + "credential="
        + credential
        + ", action="
        + action
        + ", now="
        + now
        + ", areaId="
        + areaId
        + ", selectedDoors="
        + (selectedDoors == null ? "all" : selectedDoors)
        + ", requestsDoors="
        + requestsDoorsStr
        + "}";
  }

  // processing the request of an area is creating the corresponding door requests and forwarding
  // them to all of its doors. For some it may be authorized and action will be done, for others
  // it won't be authorized and nothing will happen to them.
  public void process() {

    // make the door requests and put them into the area request to be authorized later and
    // processed later
    DirectoryAreas directoryAreas = DirectoryAreas.getInstance();
    Area area = directoryAreas.findAreaById(areaId);
    // an Area is a Space or a Partition
    if (area != null) {
      // is null when from the app we click on an action but no place is selected because
      // there (flutter) I don't control like I do in javascript that all the parameters are
      // provided

      // Make all the door requests, one for each door in the area, and process them.
      // Look for the doors in the spaces of this area that give access to them.
      GetDoorsGivingAccess visitor = new GetDoorsGivingAccess();
      area.acceptVisitor(visitor);
      Door[] doors = visitor.getResultDoors();
      for (Door door : doors) {
        if (selectedDoors != null && !selectedDoors.contains(door.getId())) {
          continue; // left out by the user
        }
        RequestReader requestReader = new RequestReader(credential, action, now, door.getId());
        requestReader.process();
        // after process() the area request contains the answer as the answer
        // to each individual door request, that is read by the simulator/Flutter app
        requests.add(requestReader);
      }
    } else {
      logger.error("Area {} not found!", areaId);
    }
  }
}

package baseNoStates.requests;

import baseNoStates.DirectoryAreas;
import baseNoStates.areas.Area;
import baseNoStates.visitor.GetDoorsWithSpace;
import org.json.JSONArray;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// Request get_doors?<areaId>: all the doors inside an area (recursively), with their state and
// the space where each one is. The user interface uses it to list the doors that a lock / unlock
// of the whole area would affect, so the user can leave some of them out
public class RequestDoors implements Request {
  private static final Logger logger = LoggerFactory.getLogger(RequestDoors.class);
  private final String areaId;
  private JSONArray doors = new JSONArray();

  public RequestDoors(String areaId) {
    this.areaId = areaId;
  }

  @Override
  public JSONObject answerToJson() {
    JSONObject json = new JSONObject();
    json.put("areaId", areaId);
    json.put("doors", doors);
    return json;
  }

  @Override
  public String toString() {
    return "RequestDoors{areaId=" + areaId + "}";
  }

  //given an area id get all the doors and spaces of that area, also, the json
  //contains the state of the door, and the spaces that are separated by the door
  @Override
  public void process() {
    Area area = DirectoryAreas.getInstance().findAreaById(areaId);
    if (area == null) {
      logger.warn("area with id {} not found", areaId);
      return; // no doors
    }
    GetDoorsWithSpace visitor = new GetDoorsWithSpace();
    area.acceptVisitor(visitor);
    doors = visitor.getResultJson();
  }
}

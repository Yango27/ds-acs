package baseNoStates.visitor;

import baseNoStates.Door;
import baseNoStates.areas.Area;
import baseNoStates.areas.Partition;
import baseNoStates.areas.Space;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// Visitor pattern, gets all the doors inside an area together with the space where each one is
// (the space it gives access to). Unlike GetDoorsGivingAccess, it keeps the space, which the user
// interface needs to navigate to the door and to show where it is
public class GetDoorsWithSpace implements Visitor {
  private static final Logger logger = LoggerFactory.getLogger(GetDoorsWithSpace.class);
  private final List<Door> doors = new ArrayList<>(); //stores the doors of given area
  private final List<Space> spaces = new ArrayList<>(); //stores spaces of given area

  @Override
  public void visitPartition(Partition partition) {
    // the results of all the sub areas are stored in the same lists
    for (Area area : partition.getAreas()) {
      area.acceptVisitor(this);
    }
  }

  @Override
  public void visitSpace(Space space) {
    logger.debug("Space {}: {} doors", space.getId(), space.getDoors().length);
    for (Door door : space.getDoors()) {
      doors.add(door);
      spaces.add(space);
    }
  }

  public List<Door> getDoors() {
    return doors;
  }

  public List<Space> getSpaces() {
    return spaces;
  }

  // json of a door (id, state, closed, from, to) plus the id of its space
  public static JSONObject doorToJson(Door door, Space space) {
    JSONObject json = door.toJson();
    json.put("space", space.getId());
    return json;
  }

  // [{"id": "D3", "state": "locked", "closed": true, "from": "exterior", "to": "hall",
  //   "space": "hall"}, ...]
  public JSONArray getResultJson() {
    JSONArray json = new JSONArray();
    for (int i = 0; i < doors.size(); i++) {
      json.put(doorToJson(doors.get(i), spaces.get(i)));
    }
    return json;
  }
}

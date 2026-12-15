package baseNoStates.visitor;

import baseNoStates.Door;
import baseNoStates.areas.Partition;
import baseNoStates.areas.Space;
import baseNoStates.doorstates.States;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// Visitor pattern, gets the propped doors inside an area, together with the space where each
// one is (the space it gives access to), so that the user interface can navigate there.
// Used by RequestChildren, so each screen knows the propped doors inside its own area.
// It reuses GetDoorsWithSpace to go through the area and keeps only the propped doors
public class GetProppedDoors implements Visitor {
  private static final Logger logger = LoggerFactory.getLogger(GetProppedDoors.class);
  private final GetDoorsWithSpace doorsVisitor = new GetDoorsWithSpace();

  //gets all the doors and spaces of that partition
  @Override
  public void visitPartition(Partition partition) {
    doorsVisitor.visitPartition(partition);
  }

  //gets all the doors and spaces of that space
  @Override
  public void visitSpace(Space space) {
    doorsVisitor.visitSpace(space);
  }

  // [{"id": "D4", "space": "hall"}, ...], empty if there is no propped door
  public JSONArray getResultJson() {
    JSONArray json = new JSONArray();
    List<Door> doors = doorsVisitor.getDoors();
    List<Space> spaces = doorsVisitor.getSpaces();
    //iterate doors, and if there's one propped, get it
    for (int i = 0; i < doors.size(); i++) {
      if (doors.get(i).getStateName().equals(States.PROPPED)) {
        JSONObject door = new JSONObject();
        door.put("id", doors.get(i).getId());
        door.put("space", spaces.get(i).getId());
        json.put(door);
      }
    }
    logger.debug("{} propped doors", json.length());
    return json;
  }
}

package baseNoStates.areas;

import baseNoStates.Door;
import baseNoStates.doorstates.States;
import baseNoStates.visitor.GetAreaState;
import baseNoStates.visitor.GetDoorsGivingAccess;
import baseNoStates.visitor.Visitor;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// composite pattern, an Area is an abstract class, that can represent a space, or a partition, that
// is a group of areas, we can see, that this allows us to represent the building and their
// partitions as a tree an Area stores their id and useful methods
// also, now in the second milestone, area is part of the visitor pattern, basically Area is a tree,
// and we can have many operations in this tree, so, in order to be able to add operations, without
// needing to change any class from the areas package we use the visitor pattern, more on Visitor
public abstract class Area {
  private static final Logger logger = LoggerFactory.getLogger(Area.class);
  protected String areaId;

  public Area(String areaId) {
    this.areaId = areaId;
  }

  public abstract void acceptVisitor(Visitor visitor);

  public String getId() {
    return areaId;
  }

  public abstract JSONObject toJson(int depth);

  protected String getState() { //gets the state of the area (look for getAreaState visitor)
    GetAreaState visitor = new GetAreaState();
    acceptVisitor(visitor);
    return visitor.getResultState();
  }

  // adds to the json of the area how many doors it has inside and how many of them are locked,
  // so the user interface can show "3/5 locked" and ask "lock the 5 doors of ...?"
  protected void putDoorsCount(JSONObject json) {
    GetDoorsGivingAccess visitor = new GetDoorsGivingAccess();
    acceptVisitor(visitor);
    Door[] doors = visitor.getResultDoors();
    int locked = 0;
    //iterate the doors of that area to get how many are locked
    for (Door door : doors) {
      if (door.getStateName().equals(States.LOCKED)) {
        locked++;
      }
    }
    logger.debug("Area {}: {} of {} doors locked", areaId, locked, doors.length);
    json.put("doors_total", doors.length);
    json.put("doors_locked", locked);
  }
}

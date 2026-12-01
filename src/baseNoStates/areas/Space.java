package baseNoStates.areas;

import baseNoStates.Door;
import baseNoStates.visitor.Visitor;
import org.json.JSONArray;
import org.json.JSONObject;

// a Space represents the leafs of the tree, and it stores all the doors in that space
public class Space extends Area {
  private Door[] doors;

  public Space(Door[] doors, String areaId) {
    super(areaId);
    this.doors = doors;
  }

  public Door[] getDoors() {
    return doors;
  }

  public void acceptVisitor(Visitor visitor) {
    visitor.visitSpace(this);
  }

  public JSONObject toJson(int depth) { // depth not used here
    JSONObject json = new JSONObject();
    json.put("class", "space");
    json.put("id", areaId);
    JSONArray jsonDoors = new JSONArray();
    for (Door d : doors) {
      jsonDoors.put(d.toJson());
    }
    json.put("access_doors", jsonDoors);
    return json;
  }
}

package baseNoStates.areas;

import baseNoStates.visitor.Visitor;
import org.json.JSONArray;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// a partition is a class that represents an Area, and it can store more Areas in them
// basically, in a tree, the partitions are those nodes that are not leafs
public class Partition extends Area {
  private static final Logger logger = LoggerFactory.getLogger(Partition.class);
  private Area[] areas;

  public Partition(Area[] areas, String areaId) {
    super(areaId);
    this.areas = areas;
  }

  public Area[] getAreas() {
    return areas;
  }

  public void acceptVisitor(Visitor visitor) {
    visitor.visitPartition(this);
  }

  public JSONObject toJson(int depth) {
    // for depth=1 only the root and children,
    // for recusive = all levels use Integer.MAX_VALUE
    logger.debug("Partition {} to json, depth {}", areaId, depth);
    JSONObject json = new JSONObject();
    json.put("class", "partition");
    json.put("id", areaId);
    json.put("state", getState());
    putDoorsCount(json);
    JSONArray jsonAreas = new JSONArray();
    if (depth > 0) {
      for (Area a : areas) {
        jsonAreas.put(a.toJson(depth - 1));
      }
      json.put("areas", jsonAreas);
    }
    return json;
  }
}

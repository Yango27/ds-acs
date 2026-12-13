package baseNoStates.requests;

import baseNoStates.DirectoryAreas;
import baseNoStates.areas.Area;
import baseNoStates.visitor.GetProppedDoors;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RequestChildren implements Request {
    private static final Logger logger = LoggerFactory.getLogger(RequestChildren.class);
    private final String areaId;
    // levels of the tree below the root: 1 for get_children (root and children),
    // Integer.MAX_VALUE for get_tree (all the areas and doors, used by the search of the UI)
    private final int depth;
    private JSONObject jsonTree;

    public RequestChildren(String areaId) {
        this(areaId, 1);
    }

    public RequestChildren(String areaId, int depth) {
        this.areaId = areaId;
        this.depth = depth;
    }

    public String getAreaId() {
        return areaId;
    }

    @Override
    public JSONObject answerToJson() {
        return jsonTree;
    }

    @Override
    public String toString() {
        return "RequestChildren{areaId=" + areaId + ", depth=" + depth + "}";
    }

    public void process() {
        Area area = DirectoryAreas.getInstance().findAreaById(areaId);
        if (area == null) {
            logger.warn("area with id {} not found", areaId);
            jsonTree = new JSONObject();
            return;
        }
        jsonTree = area.toJson(depth);
        // propped doors inside this area, for the shortcut of the user interface.
        // Only in the root: each screen asks for its own area
        GetProppedDoors visitor = new GetProppedDoors();
        area.acceptVisitor(visitor);
        jsonTree.put("propped_doors", visitor.getResultJson());
    }
}

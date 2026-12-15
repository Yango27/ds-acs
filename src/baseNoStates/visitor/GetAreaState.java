package baseNoStates.visitor;

import baseNoStates.Door;
import baseNoStates.areas.Partition;
import baseNoStates.areas.Space;
import baseNoStates.doorstates.States;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// Visitor pattern, summarizes in a single label the state of all the doors inside an area.
// Priority: propped > unlocked_shortly > open > all locked / all unlocked / partial
public class GetAreaState implements Visitor {
  public static final String PROPPED = "propped";
  public static final String UNLOCKED_SHORTLY = "unlocked_shortly";
  public static final String OPEN = "open";
  public static final String LOCKED = "locked";
  public static final String UNLOCKED = "unlocked";
  public static final String PARTIAL = "partial";
  public static final String NO_DOORS = "no_doors";

  private static final Logger logger = LoggerFactory.getLogger(GetAreaState.class);
  // reuses the visitor that collects all the doors of an area
  private final GetDoorsGivingAccess doorsVisitor = new GetDoorsGivingAccess();
  private String resultState;

  @Override
  public void visitPartition(Partition partition) {
    doorsVisitor.visitPartition(partition); //get all the doors
    resultState = computeState(doorsVisitor.getResultDoors());
    logger.debug("Partition {}: state {}", partition.getId(), resultState);
  }

  @Override
  public void visitSpace(Space space) {
    doorsVisitor.visitSpace(space); //get all the doors
    resultState = computeState(doorsVisitor.getResultDoors());
    logger.debug("Space {}: state {}", space.getId(), resultState);
  }

  public String getResultState() {
    return resultState;
  }

  // priority: propped > unlocked_shortly > open > locked / unlocked / partial
  // if any door is propped the label will be propped, same for unlocked_shortly and open
  // (with that priority), and then, if every door is locked then the label will be all locked
  // if they are all unlocked then will be all unlocked, otherwise, will be partial
  private static String computeState(Door[] doors) {
    if (doors == null || doors.length == 0) {
      return NO_DOORS;
    }
    boolean anyOpen = false;
    boolean anyUnlockedShortly = false;
    int locked = 0;
    for (Door d : doors) {
      String doorState = d.getStateName();
      if (doorState.equals(States.PROPPED)) {
        return PROPPED; // highest priority, no need to look further
      }
      if (doorState.equals(States.UNLOCKED_SHORTLY)) {
        anyUnlockedShortly = true; // can't return yet, a later door could be propped
      }
      if (!d.isClosed()) {
        anyOpen = true; // can't return yet, a later door could be propped
      }
      if (doorState.equals(States.LOCKED)) {
        locked++;
      }
    }
    if (anyUnlockedShortly) {
      return UNLOCKED_SHORTLY;
    } else if (anyOpen) {
      return OPEN;
    } else if (locked == doors.length) {
      return LOCKED;
    } else if (locked == 0) {
      return UNLOCKED;
    } else {
      return PARTIAL;
    }
  }
}

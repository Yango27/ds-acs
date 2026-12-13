package baseNoStates.doorstates;

import baseNoStates.Door;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// an abstract class that represents a state of a Door, this class follows a state pattern
// basically, instead of having a large switch case in a code, to determine what to do for each
// action based to the actual state, we can use this state pattern, that assigns an object DoorState
// to the Door, representing a state, and this object knows exactly what to do calling their methods
// open, close...
public abstract class DoorState {
  private static final Logger logger = LoggerFactory.getLogger(DoorState.class);
  protected Door door;
  protected String name;

  public DoorState(Door door) {
    this.door = door;
  }

  // methods that will be used for doing every possible action with a door
  public abstract void open();

  public abstract void close();

  public abstract void lock();

  public abstract void unlock();

  public abstract void unlockShortly();

  public abstract String returnState();

  // how important it is that an action couldn't be done, sent to the user interface
  // serious: the door couldn't end as the user wanted (e.g. lock a propped door)
  // minor: the door was already as the user wanted, the action was redundant (e.g. open an open door)
  public static final String SERIOUS = "serious";
  public static final String MINOR = "minor";

  //we make the following distinction so the front end can display differently both

  // called by a state when it can't do an action, so that the reason reaches the answer of the
  // request (RequestReader.actionError) and the user interface can show why it wasn't done
  protected void refuse(String reason) {
    logger.debug("Door {} refuses the action (serious): {}", door.getId(), reason);
    door.setActionError(reason, SERIOUS);
  }

  // same as refuse, but for redundant actions: the door was already as the user wanted
  protected void refuseMinor(String reason) {
    logger.debug("Door {} refuses the action (minor): {}", door.getId(), reason);
    door.setActionError(reason, MINOR);
  }
}

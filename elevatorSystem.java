import java.util.*;
enum Direction {
    UP, DOWN, IDLE
}
enum RequestType {
    HALL, CAR
}
enum ElevatorStatus {
    IDLE, MOVING, STOPPED
}
enum DoorState {
    OPEN, CLOSED
}

class ElevatorRequest {

    private final int sourceFloor;
    private final Integer destinationFloor;
    private final Direction direction;
    private final RequestType requestType;

    public ElevatorRequest(int sourceFloor, Integer destinationFloor,
                       Direction direction, RequestType requestType) {

    this.sourceFloor = sourceFloor;
    this.destinationFloor = destinationFloor;
    this.direction = Objects.requireNonNull(direction);
    this.requestType = Objects.requireNonNull(requestType);

    if (sourceFloor < 0 || sourceFloor > 4) {
        throw new IllegalArgumentException("Invalid source floor");
    }

    if (requestType == RequestType.HALL) {

        if (destinationFloor != null || direction == Direction.IDLE) {
            throw new IllegalArgumentException("Invalid hall request");
        }

    } else {

        if (destinationFloor == null ||
            destinationFloor < 0 || destinationFloor > 4 ||
            destinationFloor == sourceFloor) {

            throw new IllegalArgumentException("Invalid car request");
        }

        // Add the direction validation here
        Direction expectedDirection =
                destinationFloor > sourceFloor
                ? Direction.UP : Direction.DOWN;

        if (direction != expectedDirection) {
            throw new IllegalArgumentException(
                    "Direction does not match destination");
        }
    }
}

    public int getSourceFloor() {
        return sourceFloor;
    }

    public Integer getDestinationFloor() {
        return destinationFloor;
    }

    public Direction getDirection() {
        return direction;
    }

    public RequestType getRequestType() {
        return requestType;
    }
}

// ==========================================
// 3. ELEVATOR
// ==========================================

class Elevator {

    private int elevatorId;
    private int currentFloor;
    private Direction direction;
    private int capacity;
    private int currentPassengers;

    public Elevator(int elevatorId, int currentFloor, int capacity) {

    if (currentFloor < 0 || currentFloor > 4) {
        throw new IllegalArgumentException("Invalid starting floor");
    }

    if (capacity <= 0) {
        throw new IllegalArgumentException("Invalid elevator capacity");
    }
    if (elevatorId <= 0) {
    throw new IllegalArgumentException("Invalid elevator ID");
}

    this.elevatorId = elevatorId;
    this.currentFloor = currentFloor;
    this.capacity = capacity;
    this.direction = Direction.IDLE;
    this.currentPassengers = 0;
}
    private boolean isValidFloor(int floor) {
    return floor >= 0 && floor <= 4;
  }

    public boolean hasCapacity() {
        return currentPassengers < capacity;
    }

    public boolean boardPassenger() {
    if (hasCapacity()) {
        currentPassengers++;
        System.out.println("Passenger boarded Elevator " + elevatorId);
        return true;
    }

    System.out.println("Elevator is full!");
    return false;
}
    public void exitPassenger() {
    if (currentPassengers > 0) {
        currentPassengers--;
        System.out.println("Passenger exited Elevator " + elevatorId);
    } else {
        System.out.println("Elevator is empty!");
    }
}
    
    public void moveToFloor(int floor) {
        if (!isValidFloor(floor)) {
        System.out.println("Invalid destination floor!");
        return;
    }

    if (floor > currentFloor) {
        direction = Direction.UP;
    } 
    else if (floor < currentFloor) {
        direction = Direction.DOWN;
    } 
    else {
        direction = Direction.IDLE;
        System.out.println("Elevator is already at this floor.");
        return;
    }

    while (currentFloor != floor) {

        if (direction == Direction.UP) {
            currentFloor++;
        } else {
            currentFloor--;
        }
        System.out.println("Elevator " + elevatorId +
                           " reached floor " + currentFloor);
    }

    direction = Direction.IDLE;
}

    public int getElevatorId() {
    return elevatorId;
}

public int getCurrentFloor() {
    return currentFloor;
}

public Direction getDirection() {
    return direction;
}

public int getCurrentPassengers() {
    return currentPassengers;
}

public int getCapacity() {
    return capacity;
}
public void setDirection(Direction direction) {
    this.direction = direction;
}
}

// ==========================================
// 4. DISPATCH STRATEGY
// ==========================================

interface DispatchStrategy {

    Elevator selectElevator(
        ElevatorRequest request,
        List<Elevator> elevators
    );
}

// ==========================================
// 5. NEAREST CAR STRATEGY
// ==========================================

class NearestCarStrategy implements DispatchStrategy {

    @Override
public Elevator selectElevator(
        ElevatorRequest request,
        List<Elevator> elevators) {

    Elevator nearest = null;
    int minDistance = Integer.MAX_VALUE;

    for (Elevator elevator : elevators) {

        if (!elevator.hasCapacity()) {
            continue;
        }

        int distance = Math.abs(
            elevator.getCurrentFloor() - request.getSourceFloor()
        );

        if (distance < minDistance) {
            minDistance = distance;
            nearest = elevator;
        }
    }

    return nearest;
}
}

// ==========================================
// 6. SAME DIRECTION STRATEGY
// ==========================================

class SameDirectionStrategy implements DispatchStrategy {

    @Override
public Elevator selectElevator(
        ElevatorRequest request,
        List<Elevator> elevators) {

    Elevator best = null;
    int minDistance = Integer.MAX_VALUE;

    for (Elevator elevator : elevators) {

        if (!elevator.hasCapacity()) {
            continue;
        }

        boolean suitableDirection =
            elevator.getDirection() == request.getDirection();

        boolean suitablePosition = false;

        if (request.getDirection() == Direction.UP) {
            suitablePosition =
                elevator.getCurrentFloor() <= request.getSourceFloor();
        }
        else if (request.getDirection() == Direction.DOWN) {
            suitablePosition =
                elevator.getCurrentFloor() >= request.getSourceFloor();
        }

        if (suitableDirection && suitablePosition) {

            int distance = Math.abs(
                elevator.getCurrentFloor() - request.getSourceFloor()
            );

            if (distance < minDistance) {
                minDistance = distance;
                best = elevator;
            }
        }
    }

    // If no elevator is moving in the requested direction,
    // use the nearest elevator strategy.
    if (best == null) {
        return new NearestCarStrategy()
                .selectElevator(request, elevators);
    }

    return best;
}
}

// ==========================================
// 7. ELEVATOR CONTROLLER
// ==========================================

class ElevatorController {
    private List<Elevator> elevators;
    private DispatchStrategy dispatchStrategy;

    public ElevatorController(List<Elevator> elevators,DispatchStrategy dispatchStrategy) {
    this.elevators = Objects.requireNonNull(elevators);
    this.dispatchStrategy = Objects.requireNonNull(dispatchStrategy);
    }

    public Elevator requestElevator(ElevatorRequest request) {

    Elevator selectedElevator =
        dispatchStrategy.selectElevator(request, elevators);

    if (selectedElevator == null) {
        System.out.println("No elevator available!");
        return null;
    }

    System.out.println(
        "Elevator " + selectedElevator.getElevatorId()
        + " assigned to floor " + request.getSourceFloor()
    );

    return selectedElevator;
}
    public void selectDestination(Elevator elevator, int pickupFloor, int destinationFloor) {

    if (elevator == null) {
        System.out.println("No elevator assigned!");
        return;
    }

    // Check whether elevator reached the pickup floor
    if (elevator.getCurrentFloor() != pickupFloor) {
        System.out.println("Elevator has not reached pickup floor!");
        return;
    }

    boolean boarded = elevator.boardPassenger();

    if (boarded) {
        elevator.moveToFloor(destinationFloor);
        elevator.exitPassenger();
    }
}
}

public class elevatorSystem {

    public static void main(String[] args) {

        // 1. Create elevators
        Elevator e1 = new Elevator(1, 2, 5);
        Elevator e2 = new Elevator(2, 4, 5);

        e1.setDirection(Direction.UP);
        e2.setDirection(Direction.DOWN);

        List<Elevator> elevators = new ArrayList<>();
        elevators.add(e1);
        elevators.add(e2);

        // 2. Create dispatch strategy
        DispatchStrategy strategy = new SameDirectionStrategy();

        // 3. Create elevator controller
        ElevatorController controller = new ElevatorController(elevators, strategy);

        // 4. Person requests an elevator at floor 2
        ElevatorRequest request = new ElevatorRequest(2, 4, Direction.DOWN, RequestType.CAR);

        // 5. Controller selects an elevator
        Elevator assignedElevator = controller.requestElevator(request);

        // 6. Elevator moves to the pickup floor
        if (assignedElevator != null) {
            assignedElevator.moveToFloor(request.getSourceFloor());

            // 7. Passenger selects destination floor 4
            controller.selectDestination(assignedElevator,request.getSourceFloor(), request.getDestinationFloor());
        }
    }
}
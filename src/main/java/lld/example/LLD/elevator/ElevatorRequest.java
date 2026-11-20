package lld.example.LLD.elevator;

// Hall request:     new ElevatorRequest(3, Direction.UP, null, RequestType.EXTERNAL)
// Internal request: new ElevatorRequest(3, null, 8, RequestType.INTERNAL)
public class ElevatorRequest {

    private int sourceFloor;
    private Direction direction;
    private Integer destinationFloor;
    private RequestType requestType;

    public ElevatorRequest(int sourceFloor,
                           Direction direction,
                           Integer destinationFloor,
                           RequestType requestType) {
        this.sourceFloor = sourceFloor;
        this.direction = direction;
        this.destinationFloor = destinationFloor;
        this.requestType = requestType;
    }

    public int getSourceFloor() {
        return sourceFloor;
    }

    public Direction getDirection() {
        return direction;
    }

    public Integer getDestinationFloor() {
        return destinationFloor;
    }

    public RequestType getRequestType() {
        return requestType;
    }

    @Override
    public String toString() {
        return requestType == RequestType.EXTERNAL
                ? "EXTERNAL request: floor " + sourceFloor + " wants to go " + direction
                : "INTERNAL request: from floor " + sourceFloor + " to floor " + destinationFloor;
    }
}

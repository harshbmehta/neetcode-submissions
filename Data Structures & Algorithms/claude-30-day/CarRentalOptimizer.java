import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

/*
To minimize the number of cars used, process requests strictly in chronological order of pickupTime. Whenever a new request arrives:

- Check the car that finishes earliest (tracked via a Min-Heap ordered by returnTime).

- If earliestCar.returnTime <= req.pickupTime, reuse that car—no new car is needed.

- Otherwise, every currently occupied car is still out on the road, so you must allocate a new car.

(This is the classic Meeting Rooms II / Interval Partitioning greedy invariant: if the earliest-returning car isn't free, none of the others can be.)


*/

public class CarRentalOptimizer {

    public record Request(int id, int pickupTime, int returnTime) {
    }

    public record Assignment(int requestId, int carId) {
    }

    private record ActiveCar(int returnTime, int carId) {
    }

    public List<Assignment> assignCars(int N, List<Request> requests) {
        if (requests == null || requests.isEmpty()) {
            return List.of();
        }

        List<Request> sorted = new ArrayList<>(requests);
        sorted.sort(Comparator.comparingInt(Request::pickupTime)
                .thenComparingInt(Request::returnTime));

        // Min-heap of occupied cars ordered by earliest returnTime
        PriorityQueue<ActiveCar> activeCars = new PriorityQueue<>(
                Comparator.comparingInt(ActiveCar::returnTime));

        List<Assignment> assignments = new ArrayList<>(sorted.size());
        int nextCarId = 0;

        for (Request req : sorted) {
            if (!activeCars.isEmpty() && activeCars.peek().returnTime() <= req.pickupTime()) {
                ActiveCar reused = activeCars.poll();
                activeCars.offer(new ActiveCar(req.returnTime(), reused.carId()));
                assignments.add(new Assignment(req.id(), reused.carId()));
            } else {
                if (nextCarId >= N) {
                    throw new IllegalStateException("Insufficient fleet size N=" + N + " for peak overlap");
                }
                int carId = nextCarId++;
                activeCars.offer(new ActiveCar(req.returnTime(), carId));
                assignments.add(new Assignment(req.id(), carId));
            }
        }
        return assignments;
    }

    public List<Assignment> assignSmallestAvailableCarId(int N, List<Request> requests) {
        if (requests == null || requests.isEmpty()) {
            return List.of();
        }

        List<Request> sorted = new ArrayList<>(requests);
        sorted.sort(Comparator.comparingInt(Request::pickupTime)
                .thenComparingInt(Request::returnTime));

        PriorityQueue<ActiveCar> activeCars = new PriorityQueue<>(
                Comparator.comparingInt(ActiveCar::returnTime));
        PriorityQueue<Integer> availableCarIds = new PriorityQueue<>();

        int nextCarId = 0;
        List<Assignment> assignments = new ArrayList<>(sorted.size());

        for (Request req : sorted) {
            // Free up ALL cars that have returned by req.pickupTime()
            while (!activeCars.isEmpty() && activeCars.peek().returnTime() <= req.pickupTime()) {
                availableCarIds.offer(activeCars.poll().carId());
            }

            int assignedCarId;
            if (!availableCarIds.isEmpty()) {
                assignedCarId = availableCarIds.poll(); // Guaranteed smallest free ID
            } else {
                if (nextCarId >= N) {
                    throw new IllegalStateException("Insufficient fleet size N=" + N);
                }
                assignedCarId = nextCarId++;
            }

            activeCars.offer(new ActiveCar(req.returnTime(), assignedCarId));
            assignments.add(new Assignment(req.id(), assignedCarId));
        }
        return assignments;
    }

    public static void main(String[] args) {
        CarRentalOptimizer optimizer = new CarRentalOptimizer();
        List<Request> requests = List.of(
                new Request(1, 10, 20),
                new Request(2, 15, 25),
                new Request(3, 20, 30),
                new Request(4, 5, 15));
        int fleetSize = 2;
        List<Assignment> assignments = optimizer.assignCars(fleetSize, requests);
        for (Assignment assignment : assignments) {
            System.out.println("Request " + assignment.requestId() + " assigned to Car " + assignment.carId());
        }
    }
}

/*
 * 
 * Time Complexity: O(M log M) where M = requests.size() (sorting + heap
 * operations).
 * Space Complexity: O(M) for the sorted copy, heap, and output assignments.
 * 
 * 
 */

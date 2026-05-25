public class MyQueue {
    
    Node front;
    Node rear;
    
    //add seed to the end
    public void enqueue(TreeSeed seed) {
        Node n = new Node(seed);
        
        if (rear == null) {

            front = n;
            rear = n;
        }else{
            //add to the end
            rear.next = n;
            rear = n;
        }
    }

    public TreeSeed dequeue() {
        if (front == null) {
            return null;
        }
        
        TreeSeed seed = front.data;
        front = front.next;
        
        if (front == null) {
            rear = null;
        }
        
        return seed;
    }
    
    
    public TreeSeed peek() {
        if (front == null) {
            return null;
        }
        return front.data;
    }

    public void displayQueue() {
        System.out.println("--- PRIORITY ATTENTION REQUIRED (Queue) ---");
        
        if (front == null) {
            System.out.println("(No wilted seeds found. Good job!)");
            return;
        }
        
        Node current = front;
        while (current != null) {
            current.data.displayDetails();
            current = current.next;
        }
    }

}
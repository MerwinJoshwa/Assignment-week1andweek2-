import java.util.*;
import java.util.concurrent.*;

class FlashSaleManager {
    private ConcurrentHashMap<String, Integer> inventory = new ConcurrentHashMap<>();

    private ConcurrentHashMap<String, ConcurrentLinkedQueue<Integer>> waitlists = new ConcurrentHashMap<>();

    public void addProduct(String productId, int stock) {
        inventory.put(productId, stock);
        waitlists.put(productId, new ConcurrentLinkedQueue<>());
    }

    public String purchaseItem(String productId, int userId) {
        synchronized (inventory) {
            int currentStock = inventory.getOrDefault(productId, 0);

            if (currentStock > 0) {
                inventory.put(productId, currentStock - 1);
                return "Success, " + (currentStock - 1) + " units remaining";
            } else {
                ConcurrentLinkedQueue<Integer> queue = waitlists.get(productId);
                queue.add(userId);
                return "Added to waiting list, position #" + queue.size();
            }
        }
    }

    public int checkStock(String productId) {
        return inventory.getOrDefault(productId, 0);
    }
}

public class Assignment1{
    public static void main(String[] args) {
        FlashSaleManager sale = new FlashSaleManager();
        sale.addProduct("IPHONE15", 2);
        System.out.println(sale.checkStock("IPHONE15"));


        System.out.println(sale.purchaseItem("IPHONE15", 101));
        System.out.println(sale.purchaseItem("IPHONE15", 102));
        System.out.println(sale.purchaseItem("IPHONE15", 103));
    }
}

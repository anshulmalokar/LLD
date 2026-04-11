package Swiggy;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

public class Swiggy {}
/*
* The food delivery service should allow customers to browse restaurants, view menus, and place orders.
  Restaurants should be able to manage their menus, prices, and availability.
  Delivery agents should be able to accept and fulfill orders.
  The system should handle order tracking and status updates.
  The system should support multiple payment methods.
  The system should handle concurrent orders and ensure data consistency.
  The system should be scalable and handle a high volume of orders.
  The system should provide real-time notifications to customers, restaurants, and delivery agents.
* */

abstract class User {
    private  final String id;
    private final String name;
    private final String contact;

    public User(String id, String name, String contact) {
        this.id = id;
        this.name = name;
        this.contact = contact;
    }

    public String getContact() { return contact; }
}
class Customer extends User {
    public Customer(String id, String name, String contact) {
        super(id, name, contact);
    }
}
class DeliveryAgent extends User{
    private boolean isAvailable;
    public DeliveryAgent(String id, String name, String contact){
        super(id, name, contact);
        this.isAvailable = true;
    }

    public synchronized boolean isAvailable(){
        return this.isAvailable;
    }

    public synchronized void setAvailable(boolean available){
        this.isAvailable = available;
    }
}
class MenuItem {
    String name;
    double price;

    public MenuItem(String name, double price) {
        this.name = name;
        this.price = price;
    }
}
class InventoryItem{
    private MenuItem menuItem;
    private AtomicInteger stock;

    public InventoryItem(MenuItem menuItem, int stock){
        this.menuItem = menuItem;
        this.stock = new AtomicInteger(stock);
    }

    public synchronized boolean reserve(int qty){
        int currentStock = stock.get();
        if(currentStock < qty) return false;
        if(stock.compareAndSet(currentStock, currentStock - qty)){
            return true;
        }
        return false;
    }
}
class Restaurant{
    private final String id;
    private final String name;
    private final String contact;
    private final Map<String, InventoryItem> inventory = new ConcurrentHashMap<>();

    public Restaurant(String id, String name, String contact) {
        this.id = id;
        this.name = name;
        this.contact = contact;
    }

    public void addItem(MenuItem item, int qty) {
        inventory.put(item.name, new InventoryItem(item, qty));
    }

    public Collection<InventoryItem> browseMenu() {
        return inventory.values();
    }

    public boolean reserve(String itemName, int qty) {
        InventoryItem item = inventory.get(itemName);
        return item != null && item.reserve(qty);
    }

    public String getContact() {
        return contact;
    }
}
enum OrderStatus {
    CREATED,
    CONFIRMED,
    PREPARING,
    OUT_FOR_DELIVERY,
    DELIVERED,
    FAILED
}
class OrderItem {
    private final MenuItem item;
    private final int quantity;

    public OrderItem(MenuItem item, int quantity) {
        this.item = item;
        this.quantity = quantity;
    }

    public double getTotal() {
        return item.price * quantity;
    }

    public String getName() {
        return item.name;
    }

    public int getQuantity() {
        return quantity;
    }
}
class Order {
    private final String id;
    private final Customer customer;
    private final Restaurant restaurant;
    private final List<OrderItem> items;

    private final AtomicReference<OrderStatus> status =
            new AtomicReference<>(OrderStatus.CREATED);

    private DeliveryAgent agent;

    private final double totalPrice;

    public Order(String id, Customer customer, Restaurant restaurant, List<OrderItem> items) {
        this.id = id;
        this.customer = customer;
        this.restaurant = restaurant;
        this.items = items;
        this.totalPrice = calculate();
    }

    private double calculate() {
        return items.stream().mapToDouble(OrderItem::getTotal).sum();
    }

    public double getTotalPrice() { return totalPrice; }

    public void assignAgent(DeliveryAgent agent) { this.agent = agent; }

    public void updateStatus(OrderStatus s) { status.set(s); }

    public String getId() { return id; }
    public Customer getCustomer() { return customer; }
    public Restaurant getRestaurant() { return restaurant; }
    public DeliveryAgent getAgent() { return agent; }
}
interface IDeliveryStrategy{
    DeliveryAgent getDeliveryAgent(List<DeliveryAgent> deliveryAgents);
}
class NearestDeliveryAgent implements IDeliveryStrategy{
    @Override
    public DeliveryAgent getDeliveryAgent(List<DeliveryAgent> deliveryAgents) {
        for(DeliveryAgent deliveryAgent: deliveryAgents){
            if(deliveryAgent.isAvailable()){
                return deliveryAgent;
            }
        }
        return null;
    }
}
interface PaymentStrategy {
    void pay(double amount);
}
class UpiPayment implements PaymentStrategy {
    public void pay(double amount) {
        System.out.println(Thread.currentThread().getName() +
                " paid via UPI: " + amount);
    }
}
class CardPayment implements PaymentStrategy {
    public void pay(double amount) {
        System.out.println(Thread.currentThread().getName() +
                " paid via CARD: " + amount);
    }
}
class PaymentFactory {
    public static PaymentStrategy get(String type) {
        if (type.equalsIgnoreCase("upi")) return new UpiPayment();
        if (type.equalsIgnoreCase("card")) return new CardPayment();
        throw new IllegalArgumentException("Invalid payment");
    }
}
interface NotificationChannel {
    void send(String to, String message);
}
class EmailNotification implements NotificationChannel {
    public void send(String to, String message) {
        System.out.println("EMAIL -> " + to + ": " + message);
    }
}
class SMSNotification implements NotificationChannel {
    public void send(String to, String message) {
        System.out.println("SMS -> " + to + ": " + message);
    }
}
class PushNotification implements NotificationChannel {
    public void send(String to, String message) {
        System.out.println("PUSH -> " + to + ": " + message);
    }
}
class NotificationService {
    private final List<NotificationChannel> channels = List.of(
            new EmailNotification(),
            new SMSNotification(),
            new PushNotification()
    );

    public void notify(Order order, String message) {
        send(order.getCustomer().getContact(), message);
        send(order.getRestaurant().getContact(), message);

        if (order.getAgent() != null) {
            send(order.getAgent().getContact(), message);
        }
    }

    private void send(String to, String msg) {
        for (NotificationChannel c : channels) {
            c.send(to, msg);
        }
    }
}
class OrderManager{
    private static OrderManager instance = null;
    private final Map<String, Order> orderMap = new ConcurrentHashMap<>();
    private final List<DeliveryAgent> deliveryAgents = new CopyOnWriteArrayList<>();
    private IDeliveryStrategy deliveryStrategy = new NearestDeliveryAgent();
    private final NotificationService notificationService = new NotificationService();
    private OrderManager(){}
    public static synchronized OrderManager getInstance(){
        if(instance == null){
            instance = new OrderManager();
        }
        return instance;
    }

    public void registerAgent(DeliveryAgent a) {
        deliveryAgents.add(a);
    }

    public Order placeOrder(Customer customer, Restaurant restaurant, List<OrderItem> orderItems){
        synchronized (restaurant){
            Map<String, Integer> rollBackItems = new HashMap<>();
            for(OrderItem o: orderItems){
                boolean ok = restaurant.reserve(o.getName(), o.getQuantity());
                if(!ok){
                    rollback(restaurant, orderItems, rollBackItems);
                    throw new RuntimeException("Insufficient stock");
                }
                rollBackItems.put(o.getName(), o.getQuantity());
            }
            String id = UUID.randomUUID().toString();
            Order order = new Order(id, customer, restaurant, orderItems);
            orderMap.put(id, order);
            assigneAgent(order);
            notificationService.notify(order, "ORDER CREATED: " + id);
            return order;
        }
    }

    private void assigneAgent(Order o){
        DeliveryAgent agent = this.deliveryStrategy.getDeliveryAgent(this.deliveryAgents);
        o.assignAgent(agent);
    }

    private void rollback(Restaurant restaurant, List<OrderItem> items, Map<String, Integer> roolledBackItems){
        // Make use of the reservedItems and accordingly revert the changes
    }

    public void updateStatus(String orderId, OrderStatus status) {
        Order o = orderMap.get(orderId);
        if (o != null) {
            o.updateStatus(status);
            notificationService.notify(o, "STATUS: " + status);
        }
    }
}

class OrderTask implements Runnable {
    private final Customer c;
    private final Restaurant r;

    public OrderTask(Customer c, Restaurant r) {
        this.c = c;
        this.r = r;
    }

    public void run() {
        OrderManager s = OrderManager.getInstance();
        List<OrderItem> items = List.of(
                new OrderItem(new MenuItem("Pizza", 250), 2),
                new OrderItem(new MenuItem("Burger", 150), 1)
        );
        Order order = s.placeOrder(c, r, items);
        PaymentStrategy p = PaymentFactory.get("upi");
        p.pay(order.getTotalPrice());
        s.updateStatus(order.getId(), OrderStatus.CONFIRMED);
        s.updateStatus(order.getId(), OrderStatus.OUT_FOR_DELIVERY);
        s.updateStatus(order.getId(), OrderStatus.DELIVERED);
    }
}

class MainApp {
    public static void main(String[] args) throws Exception {

        Restaurant r = new Restaurant("R1", "PizzaHub", "resto@mail.com");

        r.addItem(new MenuItem("Pizza", 250), 10);
        r.addItem(new MenuItem("Burger", 150), 10);

        OrderManager s = OrderManager.getInstance();

        s.registerAgent(new DeliveryAgent("D1", "A1", "a1@mail.com"));
        s.registerAgent(new DeliveryAgent("D2", "A2", "a2@mail.com"));

        ExecutorService ex = Executors.newFixedThreadPool(5);

        for (int i = 0; i < 10; i++) {
            Customer c = new Customer("C" + i, "User" + i, "u" + i + "@mail.com");
            ex.submit(new OrderTask(c, r));
        }

        ex.shutdown();
        ex.awaitTermination(10, TimeUnit.SECONDS);

        System.out.println("SYSTEM FINISHED");
    }
}
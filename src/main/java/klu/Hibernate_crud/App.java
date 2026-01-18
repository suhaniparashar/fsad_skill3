package klu.Hibernate_crud;

import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;

public class App {

    public static void main(String[] args) {

        Logger.getLogger("org.hibernate").setLevel(Level.OFF);

        Configuration cfg = new Configuration();
        cfg.configure("hibernate.cfg.xml");

        SessionFactory factory = cfg.buildSessionFactory();
        Session session = factory.getCurrentSession();
        Transaction tx = session.beginTransaction();

        /* ================= INSERT PRODUCTS ================= */
        Product p1 = new Product();
        p1.setName("Laptop");
        p1.setDescription("Electronics");
        p1.setPrice(55000);
        p1.setQuantity(10);

        Product p2 = new Product();
        p2.setName("Mobile");
        p2.setDescription("Electronics");
        p2.setPrice(25000);
        p2.setQuantity(15);

        Product p3 = new Product();
        p3.setName("Keyboard");
        p3.setDescription("Accessories");
        p3.setPrice(1500);
        p3.setQuantity(20);

        Product p4 = new Product();
        p4.setName("Mouse");
        p4.setDescription("Accessories");
        p4.setPrice(800);
        p4.setQuantity(25);

        Product p5 = new Product();
        p5.setName("Chair");
        p5.setDescription("Furniture");
        p5.setPrice(3500);
        p5.setQuantity(5);

        session.save(p1);
        session.save(p2);
        session.save(p3);
        session.save(p4);
        session.save(p5);

        /* ================= SORTING ================= */

        System.out.println("\n--- Price ASC ---");
        List<Product> asc = session.createQuery(
                "FROM Product ORDER BY price ASC", Product.class).list();
        asc.forEach(p -> System.out.println(p.getName() + " " + p.getPrice()));

        System.out.println("\n--- Price DESC ---");
        List<Product> desc = session.createQuery(
                "FROM Product ORDER BY price DESC", Product.class).list();
        desc.forEach(p -> System.out.println(p.getName() + " " + p.getPrice()));

        System.out.println("\n--- Quantity High to Low ---");
        session.createQuery(
                "FROM Product ORDER BY quantity DESC", Product.class)
                .list()
                .forEach(p -> System.out.println(p.getName() + " " + p.getQuantity()));

        /* ================= PAGINATION ================= */

        System.out.println("\n--- First 3 Products ---");
        session.createQuery("FROM Product", Product.class)
                .setFirstResult(0)
                .setMaxResults(3)
                .list()
                .forEach(p -> System.out.println(p.getName()));

        System.out.println("\n--- Next 3 Products ---");
        session.createQuery("FROM Product", Product.class)
                .setFirstResult(3)
                .setMaxResults(3)
                .list()
                .forEach(p -> System.out.println(p.getName()));

        /* ================= AGGREGATES ================= */

        Long total = session.createQuery(
                "SELECT COUNT(*) FROM Product", Long.class).uniqueResult();
        System.out.println("\nTotal products: " + total);

        Long available = session.createQuery(
                "SELECT COUNT(*) FROM Product WHERE quantity > 0",
                Long.class).uniqueResult();
        System.out.println("Available products: " + available);

        Object[] minMax = (Object[]) session.createQuery(
                "SELECT MIN(price), MAX(price) FROM Product").uniqueResult();
        System.out.println("Min price: " + minMax[0]);
        System.out.println("Max price: " + minMax[1]);

        System.out.println("\n--- Group By Description ---");
        List<Object[]> grp = session.createQuery(
                "SELECT description, COUNT(*) FROM Product GROUP BY description")
                .list();
        for (Object[] o : grp) {
            System.out.println(o[0] + " -> " + o[1]);
        }

        /* ================= WHERE & LIKE ================= */

        System.out.println("\n--- Price Between 1000 and 10000 ---");
        session.createQuery(
                "FROM Product WHERE price BETWEEN 1000 AND 10000",
                Product.class)
                .list()
                .forEach(p -> System.out.println(p.getName()));

        System.out.println("\n--- Name Starts With 'M' ---");
        session.createQuery(
                "FROM Product WHERE name LIKE 'M%'", Product.class)
                .list()
                .forEach(p -> System.out.println(p.getName()));

        tx.commit();
        session.close();
        factory.close();
    }
}

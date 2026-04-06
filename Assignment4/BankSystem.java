import java.io.*;
import java.util.*;

class MinimumBalanceException extends Exception {
    MinimumBalanceException(String msg) {
        super(msg);
    }
}

class InsufficientFundsException extends Exception {
    InsufficientFundsException(String msg) {
        super(msg);
    }
}

class InvalidCIDException extends Exception {
    InvalidCIDException(String msg) {
        super(msg);
    }
}

class NegativeAmountException extends Exception {
    NegativeAmountException(String msg) {
        super(msg);
    }
}

class Customer implements Serializable {

    int cid;
    String cname;
    double amount;

    Customer(int cid, String cname, double amount)
            throws MinimumBalanceException,
                   InvalidCIDException,
                   NegativeAmountException {

        if (cid < 1 || cid > 20)
            throw new InvalidCIDException("CID must be between 1 and 20");

        if (amount < 0)
            throw new NegativeAmountException("Amount must be positive");

        if (amount < 1000)
            throw new MinimumBalanceException(
                    "Minimum balance must be Rs.1000");

        this.cid = cid;
        this.cname = cname;
        this.amount = amount;
    }

    void withdraw(double wth_amt)
            throws InsufficientFundsException,
                   NegativeAmountException {

        if (wth_amt < 0)
            throw new NegativeAmountException(
                    "Withdrawal amount must be positive");

        if (wth_amt > amount)
            throw new InsufficientFundsException(
                    "Insufficient Balance");

        amount -= wth_amt;
    }

    void display() {
        System.out.println(
                cid + "   " +
                cname + "   " +
                amount);
    }
}

public class BankSystem {

    static Scanner sc = new Scanner(System.in);

    static File file = new File("customers.dat");

    public static void main(String[] args) {

        int choice;

        do {

            System.out.println("\n--- Banking Menu ---");
            System.out.println("1. Create Account");
            System.out.println("2. Withdraw Amount");
            System.out.println("3. Display Customers");
            System.out.println("4. Exit");

            System.out.print("Enter choice: ");
            choice = sc.nextInt();

            switch (choice) {

                case 1:
                    createAccount();
                    break;

                case 2:
                    withdrawAmount();
                    break;

                case 3:
                    displayCustomers();
                    break;

                case 4:
                    System.out.println("Exiting...");
                    break;

                default:
                    System.out.println("Invalid choice");

            }

        } while (choice != 4);
    }

    static void createAccount() {

        try {

            System.out.print("Enter CID: ");
            int cid = sc.nextInt();

            System.out.print("Enter Name: ");
            String cname = sc.next();

            System.out.print("Enter Amount: ");
            double amount = sc.nextDouble();

            Customer c =
                    new Customer(cid, cname, amount);

            FileOutputStream fos =
                    new FileOutputStream(file, true);

            ObjectOutputStream oos;

            if (file.length() == 0)
                oos = new ObjectOutputStream(fos);
            else
                oos = new AppendableObjectOutputStream(fos);

            oos.writeObject(c);
            oos.close();

            System.out.println("Account Created Successfully");

        }

        catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    static void withdrawAmount() {

        try {

            System.out.print("Enter CID: ");
            int cid = sc.nextInt();

            System.out.print("Enter Withdraw Amount: ");
            double w_amt = sc.nextDouble();

            ArrayList<Customer> list =
                    readCustomers();

            boolean found = false;

            for (Customer c : list) {

                if (c.cid == cid) {

                    c.withdraw(w_amt);
                    found = true;

                    System.out.println("Withdrawal Successful");
                }
            }

            if (!found)
                System.out.println("Customer Not Found");

            writeCustomers(list);

        }

        catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    static void displayCustomers() {

        try {

            ArrayList<Customer> list =
                    readCustomers();

            System.out.println(
                    "\nCID   Name   Amount");

            for (Customer c : list)
                c.display();

        }

        catch (Exception e) {
            System.out.println("Error reading file");
        }
    }

    static ArrayList<Customer> readCustomers()
            throws Exception {

        ArrayList<Customer> list =
                new ArrayList<>();

        if (!file.exists())
            return list;

        ObjectInputStream ois =
                new ObjectInputStream(
                        new FileInputStream(file));

        try {

            while (true) {

                Customer c =
                        (Customer) ois.readObject();

                list.add(c);
            }

        }

        catch (EOFException e) {
            ois.close();
        }

        return list;
    }

    static void writeCustomers(
            ArrayList<Customer> list)
            throws Exception {

        ObjectOutputStream oos =
                new ObjectOutputStream(
                        new FileOutputStream(file));

        for (Customer c : list)
            oos.writeObject(c);

        oos.close();
    }
}

class AppendableObjectOutputStream
        extends ObjectOutputStream {

    AppendableObjectOutputStream(
            OutputStream out)
            throws IOException {

        super(out);
    }

    protected void writeStreamHeader()
            throws IOException {
        reset();
    }
}
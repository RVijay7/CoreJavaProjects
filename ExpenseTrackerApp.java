import java.util.Scanner;
import javax.annotation.processing.FilerException;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.util.ArrayList;
import java.util.InputMismatchException;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

class ExpenseTracking {
    User currentUser;
    ArrayList<User> users = new ArrayList<>();

    int login(String email) {
        if (users.size() == 0) {
            return 0;
        }
        for (User user : users) {
            if ((user.emailId).equals(email)) {
                Scanner usercheck = new Scanner(System.in);
                System.out.print("Enter your Password: ");
                String userpassword = usercheck.next();
                if (passwordChecker(user.password, userpassword)) {
                    currentUser = user;
                    return 1;
                } else {
                    return 3;
                }
            }
        }
        return 2;
    }

    boolean logout() {
        currentUser = null;
        return false;
    }

    void DisplayAllUsers() {
        for (int i = 0; i < users.size(); i++) {
            System.out.println((i + 1) + ". " + users.get(i).getAccountDetails());
        }
    }

    boolean signUp(User freshUser) {
        boolean key = true;
        for (User user : users) {
            if (user.emailId.equals(freshUser.emailId)) {
                key = false;
            }
        }
        if (key) {
            users.add(freshUser);
            return true;
        }
        return false;
    }

    boolean passwordChecker(String correctpass, String pass) {
        String decrypted ="";
        for(int i=0;i<correctpass.length();i++){
            char a=(char) (correctpass.charAt(i)-3);
            decrypted += a;
        }
        return decrypted.equals(pass);
    }

    void readLoginFile() {
        users.clear();
        try (BufferedReader br = new BufferedReader(new FileReader("Expensetracker/UserLogins"))) {
            String user = br.readLine();
            while (user != null) {
                String curuser[] = user.split(",");
                if (curuser.length >= 4) {
                    User u = new User(curuser[0], curuser[1], curuser[2], curuser[3]);
                    users.add(u);
                }
                user = br.readLine();
            }
        } catch (Exception e) {

        }
    }
}

class User {
    String name;
    String age;
    String emailId;
    String password;
    ArrayList<Userwallet> wallets = new ArrayList<>();
    int walletsCount = 0;
    Userwallet currentUserwallet;

    User(String name, String age, String emailId, String password) {
        this.name = name;
        this.age = age;
        this.emailId = emailId;
        this.password = password;
    }

    String getAccountDetails() {
        return "Name: " + name + "\n   Age: " + age + "\n   Email Id: " + emailId + "\n   Password: " + password;
    }

    void addUserwallet(Userwallet u) {
        wallets.add(u);
    }

    boolean displayAllUserwallet(User u1) {
        String yellow = "\u001b[33m", cyan = "\u001b[36m", red = "\u001b[31m";
        if (wallets.size() == 0) {
            System.out.println(red + "\nNo user wallet exists" + cyan);
            return false;
        } else {
            System.out.println(yellow + "\n============== User wallets ==============\n" + cyan);
            for (int i = 0; i < wallets.size(); i++) {
                if (wallets.get(i).username.equals(u1.name)) {
                    System.out.println((i + 1) + ". " + wallets.get(i).displayUserwallet());
                }
            }
            System.out.println(yellow + "\n===========================================\n" + cyan);
            walletsCount = wallets.size();
            return true;
        }

    }

    void readUserwallet() {
        wallets.clear();
        try (BufferedReader br = new BufferedReader(new FileReader("Expensetracker/Userwallets"))) {
            String user = br.readLine();

            while (user != null) {
                String curuser[] = user.split(",");
                if (curuser.length >= 3) {
                    Userwallet up = new Userwallet(curuser[0], Float.parseFloat(curuser[1]), curuser[2]);
                    if (up.username.equals(this.name)) {
                        wallets.add(up);
                    }

                }
                user = br.readLine();
            }
            walletsCount = wallets.size();
        } catch (Exception e) {

        }
    }
}

class Userwallet {
    String walletName;
    float balance;
    ArrayList<Transaction> transactions = new ArrayList<>();
    String username;

    Userwallet(String name, float balance, String username) {
        this.walletName = name;
        this.balance = balance;
        this.username = username;
    }

    void addTransaction(Transaction t) {
        transactions.add(t);
    }

    String displayUserwallet() {
        return "Name: " + walletName + "\t Amount: " + balance;
    }

    boolean DisplayAllTransaction() {
        String red = "\u001b[31m", cyan = "\u001b[36m", yellow = "\u001b[33m";
        if (this.transactions.size() == 0) {
            System.out.println(red + "\nNo transactions Available" + cyan);
            return false;
        } else {
            System.out.println(yellow + "======================= Transactions =======================\n" + cyan);
            for (Transaction t : transactions) {
                System.out.println(t.display());
            }
            System.out.println(yellow + "============================================================" + cyan);
            return true;
        }
    }

    int getBalance() {
        String  red = "\u001b[31m", yellow = "\u001b[33m", cyan = "\u001b[36m", green = "\u001B[32m";
        float total = balance;
        for (Transaction t : transactions) {
            if (t.type.equalsIgnoreCase("income")) {
                total += t.amount;
            } else if (t.type.equalsIgnoreCase("expense")) {
                total -= t.amount;
            }
        }
        if(total>=0){
            System.out.println(green+"\nCurrent Balance: " + total+cyan);
        }
        else{
            System.out.println(red+"You have no balance,you did more expense than your wallet amount"+cyan);
        }
        return (int) total;
    }

    void readTransaction() {
        transactions.clear();
        try (BufferedReader br = new BufferedReader(new FileReader("Expensetracker/Transactions"))) {
            String user;
            while ((user = br.readLine()) != null) {
                String c[] = user.split(",");
                String description;
                if (c.length > 7) {
                    description = c[7];
                } else {
                    description = "";
                }
                if (c.length >= 7) {
                    Transaction t = new Transaction(c[0], c[4], Float.parseFloat(c[1]), c[2], c[5],
                            (c[3]),
                            description,
                            Integer.parseInt(c[6]));
                    if (t.userwallet.equals(this.walletName)) {
                        transactions.add(t);
                    }
                }
            }
        } catch (Exception e) {

        }
    }
}

class Transaction {
    String paymentMethod;
    float amount;
    String type;
    String category;
    String date;
    String description;
    int members;
    String userwallet;
    String[] categories = new String[10];
    int noOfCategories = 0;

    Transaction(String userwallet, String paymentMethod, float amount, String type, String category, String date,
            int members) {
        this(userwallet, paymentMethod, amount, type, category, date, "", members);
    }

    Transaction(String userwallet, String paymentMethod, float amount, String type, String category, String date,
            String description, int members) {
        this.userwallet = userwallet;
        this.amount = amount;
        this.category = category;
        this.date = date;
        this.description = description;
        this.members = members;
        this.paymentMethod = paymentMethod;
        this.type = type;
    }

    boolean addCategory(String newCategory) {
        if (noOfCategories >= categories.length) {
            return false;
        } else {
            categories[noOfCategories++] = newCategory;
            return true;
        }
    }

    String display() {
        if (description == "") {
            return "Wallet: " + userwallet + "\nTotal Amount: " + amount + "\nPaymentMethod: " + paymentMethod +
                    "\nType: " + type + "\nCategory: " + category + "\nDate: " + date + "\nMembers: " + members
                    + "\n";
        }
        return "Wallet: " + userwallet + "\nTotal Amount: " + amount + "\nPaymentMethod: " + paymentMethod +
                "\nType: " + type + "\nCategory: " + category + "\nDate: " + date + "\nMembers: " + members
                + "\nDescription: " + description + "\n";
    }
}

class FileManagement {

    // String filename;
    // String foldername;
    // String filePath;

    // FileManagement(String filename, String folderName) {
    // this.filename = filename;
    // this.foldername = folderName;
    // this.filePath = filename + folderName;
    // }

    void createfolder(String foldername) {
        try {
            File folder = new File(foldername);
            if (!folder.exists()) {
                folder.mkdir();
            }
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    void creatingFile(String folderName, String filename) {
        String filePath = folderName + "/" + filename;
        try {
            File file = new File(filePath);
            if (!file.exists()) {
                file.createNewFile();
            }
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }
    }

    void saveDataToFile(String filepath, String data) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(filepath, true))) {
            bw.write(data);
            bw.newLine();
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }
}

public class ExpenseTrackerApp {
    static String red = "\u001b[31m", yellow = "\u001b[33m", cyan = "\u001b[36m", green = "\u001B[32m";

    public static void main(String[] args) {
        System.out.println(yellow + "==============================================");
        System.out.println("========= Welcome to Expense Tracker =========");
        System.out.println("==============================================" + cyan);

        Scanner userInput = new Scanner(System.in);
        ExpenseTracking et = new ExpenseTracking();
        FileManagement f1 = new FileManagement();
        f1.createfolder("Expensetracker");
        f1.creatingFile("Expensetracker", "UserLogins");
        f1.creatingFile("Expensetracker", "Userwallets");
        f1.creatingFile("Expensetracker", "Transactions");

        boolean key = true;

        while (key) {
            System.out.println(cyan + "\n1. Login\n2. Sign Up\n3. Exit" + cyan);
            System.out.print("\nEnter your Choice: ");
            int choice = 0;
            try {
                choice = userInput.nextInt();
            } catch (InputMismatchException i) {
                System.out.println(red + "Please give correct input" + cyan);
                userInput.nextLine();
                continue;
            }
            userInput.nextLine();

            switch (choice) {
                case 1:

                    et.readLoginFile();
                    String name;
                    while (true) {
                        System.out.print("Enter your name: ");
                        name = userInput.nextLine();
                        if (name.length() != 0) {
                            break;
                        } else {
                            System.out.println(red + "Please Give Correct Input" + cyan);
                            continue;
                        }
                    }

                    System.out.print("Enter your EmailId: ");
                    String email = userInput.next();
                    if (!emailIdcheck(email)) {
                        System.out.println(red + "Incorrect Email" + cyan);
                    } else {
                        int loginKey = et.login(email);
                        if (loginKey == 1) {
                            System.out.println(green + "\nLogin Successfully!" + cyan);
                            menu(et.currentUser);
                        } else if (loginKey == 0) {
                            System.out.println(red + "No Users Exist" + cyan);
                        } else if (loginKey == 3) {
                            System.out.println(red + "Incorrect Password" + cyan);
                        } else {
                            System.out.println(red + "Username or EmailId is Incorrect" + cyan);
                        }
                    }
                    break;

                case 2:
                    et.readLoginFile();

                    String uname;
                    while (true) {
                        System.out.print("Enter your name: ");
                        uname = userInput.nextLine();
                        if (uname.length() != 0) {
                            break;
                        } else {
                            System.out.println(red + "Please Give Correct Input" + cyan);
                            continue;
                        }
                    }

                    LocalDate date = null;
                    LocalDate currenDate = LocalDate.now();
                    // DateTimeFormatter format = DateTimeFormatter.ofPattern("yyyy-MM-dd");
                    String dob;
                    while (true) {
                        System.out.print("Enter date of birth (YYYY-MM-DD): ");
                        dob = userInput.nextLine();

                        try {
                            String datearray[] = dob.split("-");
                            if ( datearray.length==3) {
                                date = LocalDate.of(Integer.parseInt(datearray[0]),Integer.parseInt(datearray[1]),Integer.parseInt(datearray[2]));
                                if(date.isBefore(currenDate)){
                                    break;
                                }
                                else{
                                    System.out.println(red+"Invalid Date of Birth"+cyan);
                                }
                            }
                             else {
                                System.out.println(red + "Incorrect Date" + cyan);
                            }
                        } catch (DateTimeException e) {
                            System.out.println(red + "Invalid date format! Please try again." + cyan);
                        }
                        catch (NumberFormatException i){
                            System.out.println(red+"Invalid input"+cyan);
                        }
                    }
                    
                    // userInput.nextLine();
                    String uemail;
                    while (true) {
                        System.out.print("Enter your Email Id: ");
                        uemail = userInput.next();
                        if (emailIdcheck(uemail)) {
                            break;
                        } else {
                            System.out.println(red + "Incorrect Email" + cyan);
                        }
                    }

                    String upassword;
                    while (true) {
                        System.out.print("Enter your password: ");
                                char[] pass = System.console().readPassword();
                                upassword = new String(pass);
                        if (upassword.length() >= 8) {
                            break;
                        } else {
                            System.out.println(red + "Password atleast contains 8 characters" + cyan);
                            continue;
                        }
                    }

                    userInput.nextLine();

                    User u1 = new User(uname, dob, uemail, upassword);
                    if (et.signUp(u1)) {
                        System.out.println(green + "\nHello " + uname + " !" + cyan);
                        String encryptedpassWord ="";
                        for(int i=0;i<upassword.length();i++){
                            char a = (char) (upassword.charAt(i)+3);
                            encryptedpassWord+=a;
                        }
                        String data = uname + "," + dob + "," + uemail + "," + encryptedpassWord;
                        f1.saveDataToFile("Expensetracker/UserLogins", data);
                        menu(u1);
                    } else {
                        System.out.println(red + "User already Exists" + cyan);
                    }
                    break;

                case 3:
                    key = false;
                    System.out.println(green + "\nThanks for using Expense Tracker!" + cyan + "\n");
                    break;
                default:
                    System.out.println(red + "Please give Correct Input" + cyan);
            }
        }
    }

    static boolean emailIdcheck(String emailid) {
        String arr[] = emailid.split("@");
        if (arr.length == 2 && emailid.endsWith(".com") && !(emailid.startsWith("@"))) {
            return true;
        }
        return false;
    }

    static void menu(User u1) {
        Scanner userInput = new Scanner(System.in);
        FileManagement f2 = new FileManagement();
        while (true) {
            System.out.println("\n1. View all wallets\n2. Create new wallet\n3. Select wallet\n4. Delete wallet\n5. Exit");
            int userChoice;
            while (true) {
                try {
                    System.out.print("\nEnter your Choice: ");
                    userChoice = userInput.nextInt();
                    if (userChoice < 6 && userChoice > 0) {
                        break;
                    } else {
                        System.out.println(red + "Please Give Correct Input" + cyan);
                    }
                } catch (InputMismatchException i) {
                    System.out.println(red + "Please Give Correct Input" + cyan);
                    userInput.nextLine();
                }

            }

            u1.readUserwallet();
            switch (userChoice) {
                case 1:

                    u1.displayAllUserwallet(u1);
                    break;

                case 2:
                    System.out.print("\nEnter your new wallet name: ");
                    String walletName = userInput.next();
                    float balance = 0.0f;
                    while (true) {
                        try {

                            System.out.print("Enter your total amount in this wallet: ");
                            balance = userInput.nextFloat();
                            if (balance > 0) {
                                break;
                            } else {
                                System.out.println(red + "Please Give Correct Input" + cyan);
                                continue;
                            }
                        } catch (InputMismatchException i) {
                            System.out.println(red + "Please Give Correct Input" + cyan);
                            userInput.nextLine();
                        }
                    }

                    Userwallet up = new Userwallet(walletName, balance, u1.name);
                    String data = walletName + "," + balance + "," + u1.name;
                    f2.saveDataToFile("Expensetracker/Userwallets", data);
                    System.out.println(green + "\nWallet Created Successfully!" + cyan);
                    break;

                case 3:
                    if (u1.displayAllUserwallet(u1)) {
                        while(true){
                            userInput.nextLine();
                            try{
                                System.out.print("Enter your wallet number: ");
                                int curuserwallet = userInput.nextInt();
                                if (curuserwallet > 0 && curuserwallet <= u1.walletsCount) {
                                    u1.currentUserwallet = u1.wallets.get(curuserwallet - 1);
                                    afterSelection(u1.currentUserwallet);
                                    break;
                                } else {
                                    System.out.println(red + "Invalid wallet number" + cyan);
                                }
                            }
                            catch(InputMismatchException i){
                                System.out.println(red+"Please Give Correct Input"+cyan);
                            }
                        }
                       
                    }

                    break;
                    case 4:
                    if (u1.displayAllUserwallet(u1)) {
                        int walletNumberToDelete;
                        while(true){
                            try{
                                 System.out.print("Enter the wallet number you want to delete: ");
                                 walletNumberToDelete = userInput.nextInt();
                                 break;
                            }
                            catch(InputMismatchException i){
                                System.out.println(red+"Please give correct input"+cyan);
                                userInput.nextLine();
                            }

                        }
                        
                
                        if (walletNumberToDelete > 0 && walletNumberToDelete <= u1.walletsCount) {
                            
                            Userwallet walletToDelete = u1.wallets.get(walletNumberToDelete - 1);
                            u1.wallets.remove(walletNumberToDelete - 1);
                
                            ArrayList<String> allWalletLines = new ArrayList<>();
                            try (BufferedReader br = new BufferedReader(new FileReader("Expensetracker/Userwallets"))) {
                                String line;
                                while ((line = br.readLine()) != null) {
                                    allWalletLines.add(line);
                                }
                            } catch (IOException e) {}
                
                            try (FileWriter fw = new FileWriter("Expensetracker/Userwallets")) {
                                fw.write("");
                            }
                            catch(IOException i){

                            }
                
                            
                            for (String line : allWalletLines) {
                
                                String parts[] = line.split(",");
                                if (parts.length == 3) {
                                    String wName = parts[0];
                                    String wUser = parts[2];
                
                                    if (wName.equals(walletToDelete.walletName) && wUser.equals(walletToDelete.username)) {
                                        continue;
                                    }
                                }
                
                            
                                f2.saveDataToFile("Expensetracker/Userwallets", line);
                            }
                
                            System.out.println(green + "\nWallet Deleted Successfully!" + cyan);
                
                        } else {
                            System.out.println(red + "Invalid wallet number!" + cyan);
                        }
                    }
                    break;
                
                case 5:
                    return;
            }
        }
    }

    static void afterSelection(Userwallet u) {
        Scanner userInput = new Scanner(System.in);
        FileManagement f3 = new FileManagement();
        while (true) {
            System.out.println("\n1. Add Transaction\n2. View all Transaction\n3. Check Balance\n4. Exit");
            System.out.print("\nEnter your Choice: ");
            int userChoice = userInput.nextInt();
            switch (userChoice) {
                case 1:
                    float amount;
                    while(true){
                        userInput.nextLine();
                        try{
                            System.out.print("Enter the amount: ");
                            amount = userInput.nextFloat();
                            if(amount>0){
                                break;
                            }
                        }
                        catch(InputMismatchException i){
                            System.out.println(red+"Please Give Correct Input"+cyan);
                        }
                    }
                    
                    String type;
                    while (true) {
                        System.out.print("Enter the type(Income/Expense): ");
                        type = userInput.next();

                        if (type.equalsIgnoreCase("income") || type.equalsIgnoreCase("expense")) {
                            break;
                        } else {
                            System.out.println(red + "Please Give Correct Input" + cyan);
                            continue;
                        }
                    }

                    LocalDate datecheck = null;
                    String date;
                    while (true) {
                        userInput.nextLine();
                        try {
                            System.out.print("Enter a date (YYYY-MM-DD): ");
                            date = userInput.nextLine();
                            String dateArray[]=date.split("-");
                            if(dateArray.length==3){
                                datecheck = LocalDate.of(Integer.parseInt(dateArray[0]), Integer.parseInt(dateArray[1]), Integer.parseInt(dateArray[2]));
                                break;
                            }
                            else{
                                System.out.println(red+"Give Correct Input"+cyan);
                            }
                        } catch (DateTimeException e) {
                            System.out.println(red + "\nInvalid date format! Please try again." + cyan);
                        }
                        catch (NumberFormatException i){
                            System.out.println(red+"Invalid input"+cyan);
                        }
                    }
                    // int date = userInput.nextInt();
                    String paymentMethod;
                    while (true) {
                        System.out.print("Enter payment method(Card/Cash): ");
                        paymentMethod = userInput.next();
                        if (paymentMethod.equalsIgnoreCase("card") || paymentMethod.equalsIgnoreCase("cash")) {
                            break;
                        } else {
                            System.out.println(red + "Please Give Correct Input" + cyan);
                        }
                    }

                    System.out.print("Enter the category(eg:food,trip,travel,rent,...etc): ");
                    String category = userInput.next();
                    int members;
                    while(true){
                        try{
                            userInput.nextLine();
                            System.out.print("Enter number of participants: ");
                            members = userInput.nextInt();
                            userInput.nextLine();
                            if(members>0){
                                break;
                            }
                            else{
                                System.out.println(red+"Please give correct input"+cyan);
                            }
                        }
                        catch(InputMismatchException i){
                            System.out.println(red+"Please Give Correct Input"+cyan);
                        }
                        
                    }
                    
                    System.out.print("Do you want to add Description(y/n): ");
                    String check = userInput.next();
                    String description = "";
                    if (check.equalsIgnoreCase("y")) {
                        userInput.nextLine();
                        System.out.print("Enter description: ");
                        description = userInput.nextLine();
                    }
                    String data = u.walletName + "," + amount + "," + type + "," + date + "," + paymentMethod + ","
                            + category + "," + members + "," + description;
                    f3.saveDataToFile("Expensetracker/Transactions", data);
                    System.out.println(green + "\nTransaction Added Successfully !" + cyan);
                    break;

                case 2:
                    u.readTransaction();
                    u.DisplayAllTransaction();
                    break;

                case 3:
                    u.readTransaction();
                    u.getBalance();
                    break;

                case 4:
                    return;
                default:
                    System.out.println(red+"Please give correct input"+cyan);   
                    break;
                }
        }
    }
}

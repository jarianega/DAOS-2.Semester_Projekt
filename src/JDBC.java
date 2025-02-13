import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.sql.*;

public class JDBC {
    static Connection minConnection;
    static Statement stmt;
    static BufferedReader inLine;

    // 6.a
    public static void insertProduct() {
        try {
            System.out.println("Vi vil nu oprette et nyt produkt");
            System.out.println("Indtast produktets navn");
            String name = inLine.readLine();
            System.out.println("Indtast antal på lager");
            String amountInStock = inLine.readLine();
            System.out.println("Indtast produktkategori");
            String categoryName = inLine.readLine();

            String sql = "insert into product values ('" + name + "','" + amountInStock + "','" + categoryName + "')";
            System.out.println("SQL-streng er " + sql);
            stmt.execute(sql);
            System.out.println("Produktet er nu oprettet");
            if (!minConnection.isClosed()) minConnection.close();
        } catch (SQLException e) {
            switch (e.getErrorCode()) {
                case 208: {
                    System.out.println("Der findes allerede et produkt med dette navn i denne kategori");
                    break;
                }
                case 245: {
                    System.out.println("Antallet på lager skal være et tal");
                    break;
                }
                case 547: {
                    System.out.println("Kategorien eksisterer ikke");
                    break;
                }

                default:
                    System.out.println("fejlSQL:  " + e.getMessage());
            }
            ;
        } catch (Exception e) {
            System.out.println("fejl:  " + e.getMessage());
        }
    }

    // 6.b
    public static void selectTotalSaleInDkkByProductAndDate() {
        try {
            System.out.println("Indtast dato på følgende måde: ÅÅÅÅ-MM-DD");
            String date = inLine.readLine();
            System.out.println("Indtast produktnavn");
            String productName = inLine.readLine();
            String sql = "select SUM(p.price * sl.amount * (1 - (p.discount / 100))) from sale s left join salesLine sl on s.salesId = sl.salesId left join price p on sl.priceId = p.priceId left join product pr on p.productId = pr.productId where s.salesDate = '" + date + "' and pr.productName = '" + productName + "'";
            System.out.println("SQL-streng er " + sql);
            ResultSet res = stmt.executeQuery(sql);
            while (res.next()) {
                System.out.println(res.getString(1));
            }
            if (!minConnection.isClosed()) minConnection.close();
        } catch (Exception e) {
            System.out.println("fejl:  " + e.getMessage());
        }
    }

    // 6.c
    public static void insertSalesLine() {
        try {
            System.out.println("Vi vil nu oprette en ny salgslinje");
            System.out.println("Indtast antal af det ønskede produkt");
            String amount = inLine.readLine();
            System.out.println("Indtast eventuel aftalt pris");
            String negotiatedPrice = inLine.readLine();
            System.out.println("Indtast salgets ID");
            String salesId = inLine.readLine();
            System.out.println("Indtast produktprisens ID");
            String priceId = inLine.readLine();

            String selectSql = "select pr.productAmountInStock from price p " +
                    "left join product pr on p.productId = pr.productId " +
                    "where p.priceId = " + priceId;
            ResultSet res = stmt.executeQuery(selectSql);
            while (res.next()) {
                if (Integer.parseInt(res.getString(1)) < Integer.parseInt(amount)) {
                    System.out.println("Der er ikke nok produkter på lager");
                    return;
                }
            }

            String sql = "insert into salesLine values ('" + amount + "','" + negotiatedPrice + "','" + salesId + "','" + priceId + "')";
            System.out.println("SQL-streng er " + sql);
            stmt.execute(sql);
            System.out.println("Salgslinjen er nu oprettet");
            if (!minConnection.isClosed()) minConnection.close();
        } catch (SQLException e) {
            System.out.println("fejlSQL:  " + e.getMessage());
        } catch (Exception e) {
            System.out.println("fejl:  " + e.getMessage());
        }
    }


    public static void main(String[] args) {
        try {
            inLine = new BufferedReader(new InputStreamReader(System.in));
            String server = "localhost";
            String dbname = "AarhusBryghus";
            String login = "sa";
            String password = "ReallyStrong@@123";
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
            minConnection = DriverManager.getConnection("jdbc:sqlserver://" + server + ";databaseName=" + dbname +
                    ";user=" + login + ";password=" + password + ";");
            stmt = minConnection.createStatement();

            System.out.println("Indtast  ");
            System.out.println("p for insert produkt");
            System.out.println("s for select det totale salg af valgt produkt på valgt dato");
            System.out.println("sl for insert salgslinje");

            String in = inLine.readLine();
            switch (in) {
                case "p" -> insertProduct();
                case "s" -> selectTotalSaleInDkkByProductAndDate();
                case "sl" -> insertSalesLine();
                default -> System.out.println("ukendt indtastning");
            }
        } catch (Exception e) {
            System.out.println("fejl:  " + e.getMessage());
        }
    }
}
import com.sun.net.httpserver.*;
import java.io.*;
import java.net.*;
import java.util.*;

public class StockPricePredictor {

    public static void main(String[] args) throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        server.createContext("/", e -> send(e, dashboard()));
        server.createContext("/predict", StockPricePredictor::predict);
        server.createContext("/trend", StockPricePredictor::trend);
        server.createContext("/profit", StockPricePredictor::profit);
        server.createContext("/average", StockPricePredictor::average);
        server.createContext("/help", e -> send(e, help()));
        server.createContext("/about", e -> send(e, about()));

        server.start();
        System.out.println("Server running at http://localhost:8080");
    }

    /* ---------------- DASHBOARD ---------------- */
    static String dashboard() {
        return page("Dashboard",
                "<h2>Stock Price Predictor System</h2>" +
                        "<p>Simple & colorful stock analysis website</p>" +
                        menu());
    }

    static String menu() {
        return "<div class='grid'>" +
                card("Price Prediction", "🔮", "/predict") +
                card("Trend Analysis", "📶", "/trend") +
                card("Profit / Loss", "🪙", "/profit") +
                card("Moving Average", "➗", "/average") +
                card("Help", "🆘", "/help") +
                card("About", "📄", "/about") +
                "</div>";
    }

    /* ---------------- PRICE PREDICTION ---------------- */
    static void predict(HttpExchange e) throws IOException {
        Map<String,String> p = params(e);
        if (!p.containsKey("price")) {
            send(e, form("Stock Price Prediction", "Enter today's stock price", "price"));
            return;
        }
        double price = Double.parseDouble(p.get("price"));
        double predicted = price * 1.05;

        send(e, result("Predicted Stock Price", predicted,
                "Future price estimated using simple logic 🔮"));
    }

    /* ---------------- TREND ANALYSIS ---------------- */
    static void trend(HttpExchange e) throws IOException {
        Map<String,String> p = params(e);
        if (!p.containsKey("old") || !p.containsKey("new")) {
            send(e, form2("Trend Analysis",
                    "Yesterday Price","old",
                    "Today Price","new"));
            return;
        }
        double oldP = Double.parseDouble(p.get("old"));
        double newP = Double.parseDouble(p.get("new"));

        String trend = newP > oldP ? "UPWARD 🟢" : "DOWNWARD 🔴";
        send(e, page("Trend Result",
                "<h3>"+trend+"</h3>" +
                        "<p>Shows stock market movement</p>" +
                        back()));
    }

    /* ---------------- PROFIT / LOSS ---------------- */
    static void profit(HttpExchange e) throws IOException {
        Map<String,String> p = params(e);
        if (!p.containsKey("buy") || !p.containsKey("sell")) {
            send(e, form2("Profit / Loss Calculator",
                    "Buying Price","buy",
                    "Selling Price","sell"));
            return;
        }
        double buy = Double.parseDouble(p.get("buy"));
        double sell = Double.parseDouble(p.get("sell"));
        double diff = sell - buy;

        String msg = diff >= 0 ?
                "Profit: ₹" + String.format("%.2f", diff) + " 🪙" :
                "Loss: ₹" + String.format("%.2f", Math.abs(diff)) + " 🔴";

        send(e, page("Profit / Loss Result",
                "<h3>"+msg+"</h3>" +
                        "<p>Investment result calculation</p>" +
                        back()));
    }

    /* ---------------- MOVING AVERAGE ---------------- */
    static void average(HttpExchange e) throws IOException {
        Map<String,String> p = params(e);
        if (!p.containsKey("p1")) {
            send(e, page("Moving Average",
                    "<p>Average of 3 stock prices ➗</p>" +
                            "<form>" +
                            input("Price 1","p1") +
                            input("Price 2","p2") +
                            input("Price 3","p3") +
                            "<button>Calculate</button></form>" +
                            back()));
            return;
        }
        double avg = (Double.parseDouble(p.get("p1")) +
                Double.parseDouble(p.get("p2")) +
                Double.parseDouble(p.get("p3"))) / 3;

        send(e, result("Moving Average", avg,
                "Indicates price stability ➗"));
    }

    /* ---------------- HELP ---------------- */
    static String help() {
        return page("Help",
                "<ul style='text-align:left'>" +
                        "<li>Price Prediction estimates future stock value 🔮</li>" +
                        "<li>Trend Analysis shows market direction 📶</li>" +
                        "<li>Profit/Loss shows trading outcome 🪙</li>" +
                        "<li>Moving Average smooths price data ➗</li>" +
                        "</ul>" + back());
    }

    /* ---------------- ABOUT ---------------- */
    static String about() {
        return page("About Project",
                "<p><b>Stock Price Predictor System</b></p>" +
                        "<p>Developed using Core Java</p>" +
                        "<p>Single-file colorful web application</p>" +
                        "<p>Academic Mini Project 📄</p>" +
                        back());
    }

    /* ---------------- UI HELPERS ---------------- */
    static String page(String title, String body) {
        return "<html><head><title>"+title+"</title>" +
                "<style>" +
                "body{font-family:Arial;background:linear-gradient(#81ecec,#74b9ff);}" +
                ".box{background:white;width:460px;margin:50px auto;padding:20px;border-radius:12px;}" +
                ".grid{display:grid;grid-template-columns:1fr 1fr;gap:12px;}" +
                ".card{background:#0984e3;color:white;padding:15px;border-radius:10px;" +
                "display:flex;justify-content:space-between;text-decoration:none;font-weight:bold;}" +
                "input,button{width:90%;padding:8px;margin:5px;border-radius:6px;}" +
                "button{background:#00b894;color:white;border:none;}" +
                "a{text-decoration:none;color:#2d3436;}" +
                "</style></head>" +
                "<body><div class='box'>"+body+"</div></body></html>";
    }

    static String card(String text, String emoji, String link) {
        return "<a class='card' href='"+link+"'><span>"+text+"</span><span>"+emoji+"</span></a>";
    }

    static String form(String title, String placeholder, String name) {
        return page(title,
                "<form>" +
                        input(placeholder,name) +
                        "<button>Submit</button></form>" +
                        back());
    }

    static String form2(String title, String p1, String n1, String p2, String n2) {
        return page(title,
                "<form>" +
                        input(p1,n1) +
                        input(p2,n2) +
                        "<button>Submit</button></form>" +
                        back());
    }

    static String input(String placeholder, String name) {
        return "<input name='"+name+"' placeholder='"+placeholder+"' required>";
    }

    static String result(String title, double value, String desc) {
        return page(title,
                "<h3>₹"+String.format("%.2f",value)+"</h3>" +
                        "<p>"+desc+"</p>" +
                        back());
    }

    static String back() {
        return "<br><a href='/'>⬅️ Back to Dashboard</a>";
    }

    static void send(HttpExchange e, String r) throws IOException {
        e.sendResponseHeaders(200, r.getBytes().length);
        e.getResponseBody().write(r.getBytes());
        e.close();
    }

    static Map<String,String> params(HttpExchange e) {
        Map<String,String> map = new HashMap<>();
        String q = e.getRequestURI().getQuery();
        if (q == null) return map;
        for (String s : q.split("&")) {
            String[] p = s.split("=");
            if (p.length == 2) map.put(p[0], p[1]);
        }
        return map;
    }
}

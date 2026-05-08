package com.example.demo.config;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.example.demo.model.Consumer;
import com.example.demo.model.Coupon;
import com.example.demo.model.Farmer;
import com.example.demo.model.Inquiry;
import com.example.demo.model.InquiryMessage;
import com.example.demo.model.Order;
import com.example.demo.model.OrderItem;
import com.example.demo.model.Product;
import com.example.demo.model.ProductImage;
import com.example.demo.model.Review;
import com.example.demo.model.User;
import com.example.demo.model.WishlistItem;
import com.example.demo.repository.ConsumerRepository;
import com.example.demo.repository.CouponRepository;
import com.example.demo.repository.FarmerRepository;
import com.example.demo.repository.InquiryRepository;
import com.example.demo.repository.OrderRepository;
import com.example.demo.repository.ProductRepository;
import com.example.demo.repository.ReviewRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.repository.WishlistItemRepository;
import com.example.demo.service.UserService;
import com.example.demo.util.ProductIdGenerator;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);
    private static final Random RNG = new Random(42);

    @Autowired private UserService userService;
    @Autowired private UserRepository userRepository;
    @Autowired private FarmerRepository farmerRepository;
    @Autowired private ConsumerRepository consumerRepository;
    @Autowired private ProductRepository productRepository;
    @Autowired private OrderRepository orderRepository;
    @Autowired private ReviewRepository reviewRepository;
    @Autowired private WishlistItemRepository wishlistRepository;
    @Autowired private CouponRepository couponRepository;
    @Autowired private InquiryRepository inquiryRepository;
    @Autowired private ProductIdGenerator productIdGenerator;

    private final List<Farmer> farmers = new ArrayList<>();
    private final List<Consumer> consumers = new ArrayList<>();
    private final List<Product> products = new ArrayList<>();

    @Override
    public void run(String... args) throws Exception {
        if (!userRepository.existsByUsernameAndUserType("admin", "ADMIN")) {
            User admin = userService.registerAdmin("admin", "Admin@2026");
            logger.info("Seed: admin created (uniqueId={})", admin.getUniqueId());
        }

        boolean seedFromScratch = farmerRepository.count() == 0
                && consumerRepository.count() == 0
                && productRepository.count() == 0;

        if (seedFromScratch) {
            logger.info("Seed: empty DB detected, generating large dataset...");
            seedFarmers();
            seedConsumers();
            seedProducts();
            seedOrders();
            seedReviews();
            seedWishlistItems();
            seedCoupons();
            seedInquiries();
        } else {
            logger.info("Seed: existing data found, skipping bulk generation");
        }

        logger.info("Seed: complete. farmers={} consumers={} products={} orders={} reviews={} wishlist={} coupons={} inquiries={}",
                farmerRepository.count(), consumerRepository.count(), productRepository.count(),
                orderRepository.count(), reviewRepository.count(), wishlistRepository.count(),
                couponRepository.count(), inquiryRepository.count());
    }

    // ---------- name & geography pools ----------

    private static final String[] FARMER_FIRST_NAMES = {
            "Ramesh", "Suresh", "Anita", "Vijay", "Lakshmi", "Hari", "Meera", "Balu",
            "Gopal", "Saroj", "Mahesh", "Kamala", "Devraj", "Sushila", "Mohan", "Radha",
            "Bhavesh", "Geeta", "Pradeep", "Sunita", "Naresh", "Shanti", "Kishan", "Padma",
            "Manjeet", "Asha", "Dinesh", "Bhavna", "Yogendra", "Rekha", "Sanjay", "Indira"
    };
    private static final String[] FARMER_LAST_NAMES = {
            "Kumar", "Patil", "Devi", "Rao", "Iyer", "Singh", "Joshi", "Reddy",
            "Yadav", "Sharma", "Naidu", "Pawar", "Shukla", "Gowda", "Bhagat", "Chowdhary",
            "Pandey", "Thakur", "Nair", "Choudhary", "Kashyap", "Solanki", "Bhatt", "Tiwari",
            "Behera", "Mahato", "Barman", "Mahanta", "Sahu", "Mali"
    };
    private static final String[] CONSUMER_FIRST_NAMES = {
            "Arjun", "Priya", "Karan", "Neha", "Rohit", "Sneha", "Aditya", "Kavya",
            "Siddharth", "Isha", "Vikram", "Pooja", "Aman", "Shreya", "Rahul", "Tara",
            "Nikhil", "Anjali", "Devansh", "Riya", "Harsh", "Aarti", "Ajay", "Bhavya",
            "Chirag", "Diya", "Eshan", "Falguni", "Gaurav", "Hema", "Ishaan", "Jhanvi",
            "Kabir", "Leena", "Manav", "Nisha", "Om", "Payal", "Quasim", "Ritvik",
            "Saanvi", "Tanvi", "Uday", "Varun", "Vidya", "Wasim", "Xena", "Yash",
            "Zara", "Aakash", "Bhumi", "Chinmay", "Devika", "Esha"
    };
    private static final String[] CONSUMER_LAST_NAMES = {
            "Shah", "Nair", "Mehta", "Kapoor", "Verma", "Pillai", "Bose", "Menon",
            "Rao", "Gupta", "Agarwal", "Trivedi", "Khatri", "Saxena", "Bhatia", "Chopra",
            "Malhotra", "Sinha", "Sengupta", "Mukherjee", "Das", "Banerjee", "Chatterjee", "Iyengar",
            "Krishnan", "Subramanian", "Pradhan", "Singh", "Kohli", "Bhatt", "Goswami", "Tripathi"
    };
    private static final String[][] STATES_DISTRICTS = {
            {"Punjab", "Ludhiana", "Khanna"},
            {"Punjab", "Amritsar", "Ajnala"},
            {"Maharashtra", "Pune", "Baramati"},
            {"Maharashtra", "Nashik", "Niphad"},
            {"Maharashtra", "Solapur", "Madha"},
            {"Uttar Pradesh", "Varanasi", "Ramnagar"},
            {"Uttar Pradesh", "Lucknow", "Malihabad"},
            {"Uttar Pradesh", "Meerut", "Sardhana"},
            {"Karnataka", "Mysuru", "Srirangapatna"},
            {"Karnataka", "Bengaluru Rural", "Devanahalli"},
            {"Karnataka", "Kodagu", "Madikeri"},
            {"Tamil Nadu", "Thanjavur", "Kumbakonam"},
            {"Tamil Nadu", "Coimbatore", "Pollachi"},
            {"Tamil Nadu", "Erode", "Bhavani"},
            {"Rajasthan", "Jaipur", "Sanganer"},
            {"Rajasthan", "Udaipur", "Mavli"},
            {"Madhya Pradesh", "Indore", "Mhow"},
            {"Madhya Pradesh", "Bhopal", "Berasia"},
            {"Andhra Pradesh", "Anantapur", "Hindupur"},
            {"Andhra Pradesh", "Guntur", "Mangalagiri"},
            {"Telangana", "Warangal", "Hanamkonda"},
            {"Gujarat", "Surat", "Olpad"},
            {"Gujarat", "Ahmedabad", "Sanand"},
            {"Kerala", "Wayanad", "Sulthan Bathery"},
            {"Kerala", "Idukki", "Munnar"},
            {"Haryana", "Karnal", "Nilokheri"},
            {"Bihar", "Patna", "Phulwari"},
            {"Odisha", "Cuttack", "Salipur"},
            {"West Bengal", "Bardhaman", "Memari"},
            {"Assam", "Jorhat", "Titabor"}
    };
    private static final String[][] CONSUMER_CITIES = {
            {"Delhi", "Central Delhi", "Karol Bagh"},
            {"Delhi", "South Delhi", "Hauz Khas"},
            {"Delhi", "New Delhi", "Connaught Place"},
            {"Karnataka", "Bengaluru Urban", "Indiranagar"},
            {"Karnataka", "Bengaluru Urban", "Koramangala"},
            {"Karnataka", "Bengaluru Urban", "Whitefield"},
            {"Maharashtra", "Mumbai Suburban", "Bandra West"},
            {"Maharashtra", "Mumbai Suburban", "Andheri East"},
            {"Maharashtra", "Mumbai City", "Lower Parel"},
            {"Maharashtra", "Pune", "Kothrud"},
            {"Maharashtra", "Pune", "Hinjewadi"},
            {"Telangana", "Hyderabad", "Banjara Hills"},
            {"Telangana", "Hyderabad", "Gachibowli"},
            {"Telangana", "Hyderabad", "Madhapur"},
            {"Tamil Nadu", "Chennai", "T Nagar"},
            {"Tamil Nadu", "Chennai", "Velachery"},
            {"Tamil Nadu", "Chennai", "Adyar"},
            {"West Bengal", "Kolkata", "Salt Lake"},
            {"West Bengal", "Kolkata", "Park Street"},
            {"Uttar Pradesh", "Lucknow", "Hazratganj"},
            {"Uttar Pradesh", "Noida", "Sector 18"},
            {"Uttar Pradesh", "Ghaziabad", "Indirapuram"},
            {"Gujarat", "Ahmedabad", "Navrangpura"},
            {"Gujarat", "Surat", "Adajan"},
            {"Kerala", "Ernakulam", "Kochi"},
            {"Kerala", "Thiruvananthapuram", "Kowdiar"},
            {"Punjab", "Ludhiana", "Model Town"},
            {"Haryana", "Gurugram", "Sector 56"},
            {"Rajasthan", "Jaipur", "Malviya Nagar"},
            {"Madhya Pradesh", "Bhopal", "Arera Colony"}
    };

    // ---------- product templates ----------

    private record ProductTemplate(String type, String name, String title, String description,
                                   String unit, double weight, double price, String paymentOption,
                                   String hexColor) {}

    private static final List<ProductTemplate> PRODUCT_CATALOG = List.of(
            new ProductTemplate("Cereals", "Wheat", "Premium Sharbati Wheat", "Stone-ground Sharbati wheat from Punjab fields, freshly harvested.", "kg", 5.0, 220.0, "on-pickup", "#d2b48c"),
            new ProductTemplate("Cereals", "Wheat", "Lokwan Wheat", "Soft Lokwan variety, ideal for chapatis and breads.", "kg", 5.0, 200.0, "on-pickup", "#deb887"),
            new ProductTemplate("Cereals", "Rice", "Basmati 1121", "Long-grain aromatic basmati, aged 12 months.", "kg", 5.0, 280.0, "pre-pickup", "#f5deb3"),
            new ProductTemplate("Cereals", "Rice", "Sona Masoori Rice", "Light, fluffy Sona Masoori — perfect for everyday meals.", "kg", 5.0, 180.0, "on-pickup", "#fff8dc"),
            new ProductTemplate("Cereals", "Rice", "Ponni Boiled Rice", "Plump Ponni rice, parboiled and aged.", "kg", 5.0, 220.0, "on-pickup", "#fafad2"),
            new ProductTemplate("Cereals", "Rice", "Red Rice", "Native red rice rich in iron and fiber.", "kg", 2.0, 160.0, "on-pickup", "#cd5c5c"),
            new ProductTemplate("Cereals", "Maize", "Yellow Maize", "Bright yellow maize kernels, ideal for rotis and animal feed.", "kg", 10.0, 45.0, "on-pickup", "#ffd700"),
            new ProductTemplate("Cereals", "Ragi", "Finger Millet (Ragi)", "Native red ragi grains, ideal for porridge and rotis.", "kg", 2.0, 110.0, "on-pickup", "#a0522d"),
            new ProductTemplate("Cereals", "Bajra", "Pearl Millet (Bajra)", "Whole pearl millet — high in fiber and minerals.", "kg", 2.0, 100.0, "on-pickup", "#bdb76b"),
            new ProductTemplate("Cereals", "Jowar", "Sorghum (Jowar)", "White jowar, gluten-free and hearty.", "kg", 2.0, 95.0, "on-pickup", "#f0e68c"),

            new ProductTemplate("Pulses", "Chickpea", "Desi Kabuli Chana", "Bold cream-coloured chana with a buttery texture.", "kg", 2.0, 140.0, "on-pickup", "#daa520"),
            new ProductTemplate("Pulses", "Chickpea", "Black Chana", "Whole brown chana, protein-packed.", "kg", 2.0, 130.0, "on-pickup", "#8b4513"),
            new ProductTemplate("Pulses", "Toor Dal", "Tuvaram Paruppu (Toor Dal)", "Premium toor dal, no polishing.", "kg", 2.0, 180.0, "on-pickup", "#fbc02d"),
            new ProductTemplate("Pulses", "Moong Dal", "Moong Dal (Split)", "Yellow split moong dal, light and easy to cook.", "kg", 2.0, 160.0, "on-pickup", "#ffd54f"),
            new ProductTemplate("Pulses", "Urad Dal", "Whole Urad Dal", "Black gram, ideal for dosa and idli batter.", "kg", 2.0, 170.0, "on-pickup", "#3e2723"),
            new ProductTemplate("Pulses", "Masoor", "Red Masoor Dal", "Quick-cooking red lentils.", "kg", 2.0, 150.0, "on-pickup", "#ff7043"),
            new ProductTemplate("Pulses", "Rajma", "Kashmiri Rajma", "Dark red kidney beans from Kashmir.", "kg", 1.0, 220.0, "on-pickup", "#a93226"),
            new ProductTemplate("Pulses", "Lobia", "Black-Eyed Peas", "Creamy black-eyed peas, mild and versatile.", "kg", 1.0, 180.0, "on-pickup", "#fff5e6"),

            new ProductTemplate("Vegetables", "Onion", "Nashik Red Onion", "Pungent red onions from Maharashtra.", "kg", 10.0, 35.0, "on-pickup", "#a0522d"),
            new ProductTemplate("Vegetables", "Onion", "Bellary Red Onion", "Crisp red onions from Karnataka.", "kg", 10.0, 38.0, "on-pickup", "#9c2706"),
            new ProductTemplate("Vegetables", "Tomato", "Farm Fresh Tomatoes", "Ripe red tomatoes plucked yesterday.", "kg", 5.0, 40.0, "pre-pickup", "#e74c3c"),
            new ProductTemplate("Vegetables", "Potato", "Pukhraj Potatoes", "Smooth-skinned, nutty Pukhraj potatoes.", "kg", 10.0, 28.0, "on-pickup", "#deb887"),
            new ProductTemplate("Vegetables", "Brinjal", "Purple Brinjal", "Glossy purple brinjals, tender skin.", "kg", 3.0, 60.0, "on-pickup", "#673ab7"),
            new ProductTemplate("Vegetables", "Garlic", "Indore Garlic", "Plump white garlic bulbs from MP.", "kg", 1.0, 220.0, "on-pickup", "#f5f5dc"),
            new ProductTemplate("Vegetables", "Ginger", "Wayanad Ginger", "Aromatic, fibrous ginger from Kerala.", "kg", 1.0, 180.0, "on-pickup", "#c2b280"),
            new ProductTemplate("Vegetables", "Carrot", "Ooty Carrots", "Sweet hill carrots from Tamil Nadu.", "kg", 2.0, 70.0, "on-pickup", "#ff8c00"),
            new ProductTemplate("Vegetables", "Cauliflower", "White Cauliflower", "Compact, dense white florets.", "kg", 2.0, 50.0, "on-pickup", "#fffafa"),
            new ProductTemplate("Vegetables", "Cabbage", "Hill Cabbage", "Tight, crunchy green cabbage.", "kg", 2.0, 40.0, "on-pickup", "#90ee90"),
            new ProductTemplate("Vegetables", "Spinach", "Palak (Spinach)", "Tender baby spinach leaves, just-picked.", "kg", 1.0, 45.0, "on-pickup", "#388e3c"),
            new ProductTemplate("Vegetables", "Okra", "Ladyfinger (Okra)", "Tender 4-inch okra, no fibres.", "kg", 1.0, 60.0, "on-pickup", "#7cb342"),
            new ProductTemplate("Vegetables", "Pumpkin", "Sweet Pumpkin", "Orange-fleshed sweet pumpkin.", "kg", 5.0, 30.0, "on-pickup", "#ff7f24"),
            new ProductTemplate("Vegetables", "Bottle Gourd", "Lauki", "Tender lauki, ideal for sabzi.", "kg", 2.0, 35.0, "on-pickup", "#9acd32"),

            new ProductTemplate("Fruits", "Mango", "Dasheri Mangoes", "Sweet Dasheri mangoes from Malihabad belt.", "kg", 3.0, 180.0, "pre-pickup", "#ffb300"),
            new ProductTemplate("Fruits", "Mango", "Alphonso Mangoes", "Premium Hapus from Ratnagiri.", "kg", 3.0, 350.0, "pre-pickup", "#ff8f00"),
            new ProductTemplate("Fruits", "Mango", "Banganapalli Mangoes", "Large, fiberless Andhra mangoes.", "kg", 3.0, 220.0, "pre-pickup", "#fbc02d"),
            new ProductTemplate("Fruits", "Guava", "Allahabad Guava", "Crisp, slightly tangy Allahabad-variety guavas.", "kg", 3.0, 120.0, "on-pickup", "#9ccc65"),
            new ProductTemplate("Fruits", "Banana", "Hill Bananas (Yelakki)", "Petite, sweet Yelakki bananas.", "kg", 3.0, 90.0, "on-pickup", "#fff176"),
            new ProductTemplate("Fruits", "Banana", "Robusta Bananas", "Large, firm Robusta variety.", "kg", 5.0, 60.0, "on-pickup", "#fdd835"),
            new ProductTemplate("Fruits", "Pomegranate", "Bhagwa Pomegranate", "Ruby-red, juicy arils.", "kg", 2.0, 180.0, "pre-pickup", "#c62828"),
            new ProductTemplate("Fruits", "Pineapple", "Kerala Pineapple", "Sun-ripened sweet pineapples.", "kg", 1.0, 80.0, "on-pickup", "#fdd835"),
            new ProductTemplate("Fruits", "Papaya", "Red Lady Papaya", "Sweet red-fleshed papayas.", "kg", 2.0, 70.0, "on-pickup", "#ff7043"),
            new ProductTemplate("Fruits", "Grapes", "Bangalore Blue Grapes", "Deep-purple sweet grapes.", "kg", 2.0, 140.0, "pre-pickup", "#4a148c"),
            new ProductTemplate("Fruits", "Lemon", "Kagzi Lemons", "Thin-skinned, juicy lemons.", "kg", 1.0, 80.0, "on-pickup", "#fff176"),
            new ProductTemplate("Fruits", "Coconut", "Tender Coconuts", "Hydrating tender coconuts.", "kg", 5.0, 40.0, "on-pickup", "#bcaaa4"),

            new ProductTemplate("Spices", "Turmeric", "Organic Turmeric Powder", "Single-origin organic turmeric, sun-dried and stone-ground.", "g", 500.0, 320.0, "on-pickup", "#ffa000"),
            new ProductTemplate("Spices", "Coriander", "Whole Coriander Seeds", "Aromatic whole coriander seeds.", "g", 500.0, 180.0, "on-pickup", "#827717"),
            new ProductTemplate("Spices", "Pepper", "Malabar Black Pepper", "Bold, sharp Malabar peppercorns.", "g", 250.0, 360.0, "pre-pickup", "#3e2723"),
            new ProductTemplate("Spices", "Cumin", "Jeera (Whole Cumin)", "Earthy whole cumin seeds.", "g", 500.0, 340.0, "on-pickup", "#8d6e63"),
            new ProductTemplate("Spices", "Cardamom", "Green Cardamom", "Premium Idukki cardamom pods.", "g", 100.0, 480.0, "pre-pickup", "#aed581"),
            new ProductTemplate("Spices", "Mustard", "Brown Mustard Seeds", "Pungent brown mustard seeds.", "g", 500.0, 140.0, "on-pickup", "#5d4037"),
            new ProductTemplate("Spices", "Chilli", "Guntur Red Chillies", "Fiery dry red chillies from Andhra.", "g", 250.0, 280.0, "on-pickup", "#b71c1c"),
            new ProductTemplate("Spices", "Cinnamon", "True Cinnamon Sticks", "Genuine Ceylon cinnamon quills.", "g", 100.0, 220.0, "pre-pickup", "#6d4c41"),
            new ProductTemplate("Spices", "Cloves", "Whole Cloves", "Aromatic whole cloves.", "g", 100.0, 320.0, "on-pickup", "#3e2723"),
            new ProductTemplate("Spices", "Asafoetida", "Pure Hing", "Pungent Iranian asafoetida.", "g", 50.0, 240.0, "on-pickup", "#fbc02d"),

            new ProductTemplate("Beverages", "Coffee", "Coorg Arabica Coffee Beans", "Single-estate Coorg Arabica.", "g", 500.0, 480.0, "pre-pickup", "#3e2723"),
            new ProductTemplate("Beverages", "Coffee", "Chikmagalur Robusta", "Bold, full-bodied robusta.", "g", 500.0, 380.0, "pre-pickup", "#5d4037"),
            new ProductTemplate("Beverages", "Tea", "Darjeeling Tea", "First-flush Darjeeling tea leaves.", "g", 250.0, 380.0, "pre-pickup", "#388e3c"),
            new ProductTemplate("Beverages", "Tea", "Assam CTC Tea", "Strong Assam CTC for chai.", "g", 500.0, 280.0, "on-pickup", "#33691e"),
            new ProductTemplate("Beverages", "Tea", "Nilgiri Green Tea", "Light Nilgiri green leaves.", "g", 200.0, 320.0, "on-pickup", "#558b2f"),

            new ProductTemplate("Dry Fruits", "Almonds", "California Almonds", "Crunchy whole almonds.", "g", 500.0, 480.0, "pre-pickup", "#a1887f"),
            new ProductTemplate("Dry Fruits", "Cashews", "W320 Cashews", "Premium W320 grade cashews.", "g", 500.0, 540.0, "pre-pickup", "#f5e6c4"),
            new ProductTemplate("Dry Fruits", "Walnuts", "Kashmiri Walnut Halves", "Fresh, light walnut halves.", "g", 500.0, 580.0, "pre-pickup", "#6d4c41"),
            new ProductTemplate("Dry Fruits", "Raisins", "Black Raisins", "Sweet black raisins, seedless.", "g", 500.0, 280.0, "on-pickup", "#3e2723"),
            new ProductTemplate("Dry Fruits", "Dates", "Medjool Dates", "Soft, caramel-sweet Medjool dates.", "g", 500.0, 420.0, "pre-pickup", "#5d4037"),

            new ProductTemplate("Oilseeds", "Soybean", "Yellow Soybean", "Non-GMO yellow soybeans.", "kg", 5.0, 90.0, "on-pickup", "#fbc02d"),
            new ProductTemplate("Oilseeds", "Mustard", "Mustard Seeds (Yellow)", "Cold-press grade mustard seeds.", "kg", 2.0, 130.0, "on-pickup", "#fdd835"),
            new ProductTemplate("Oilseeds", "Sesame", "White Sesame Seeds", "Hulled white sesame seeds.", "g", 500.0, 220.0, "on-pickup", "#fffaf0"),
            new ProductTemplate("Oilseeds", "Sunflower", "Sunflower Seeds", "Cold-pressed grade sunflower seeds.", "kg", 1.0, 140.0, "on-pickup", "#f57c00"),

            new ProductTemplate("Sweeteners", "Jaggery", "Anantapur Palm Jaggery", "Traditional palm jaggery, no chemicals.", "kg", 1.0, 180.0, "on-pickup", "#6d4c41"),
            new ProductTemplate("Sweeteners", "Jaggery", "Kolhapuri Jaggery", "Sugarcane jaggery from Maharashtra.", "kg", 1.0, 110.0, "on-pickup", "#a0522d"),
            new ProductTemplate("Sweeteners", "Honey", "Wildflower Honey", "Raw, unfiltered wildflower honey.", "g", 500.0, 380.0, "on-pickup", "#ffb300"),
            new ProductTemplate("Sweeteners", "Honey", "Forest Honey", "Multi-flora forest honey.", "g", 500.0, 420.0, "pre-pickup", "#bf360c"),

            new ProductTemplate("Dairy", "Ghee", "Cow A2 Ghee", "Bilona-method A2 cow ghee.", "g", 500.0, 720.0, "pre-pickup", "#fff8dc"),
            new ProductTemplate("Dairy", "Butter", "Hand-Churned Butter", "Fresh hand-churned white butter.", "g", 500.0, 380.0, "pre-pickup", "#fffacd"),

            new ProductTemplate("Flours", "Wheat Flour", "Stone-Ground Atta", "Whole wheat atta, stone-milled.", "kg", 5.0, 240.0, "on-pickup", "#d2b48c"),
            new ProductTemplate("Flours", "Besan", "Pure Besan (Gram Flour)", "Sieved besan from desi chana.", "kg", 1.0, 140.0, "on-pickup", "#f5d76e"),
            new ProductTemplate("Flours", "Rice Flour", "Fine Rice Flour", "Mill-fresh fine rice flour.", "kg", 1.0, 90.0, "on-pickup", "#fffaf0")
    );

    // ---------- seeders ----------

    private void seedFarmers() {
        int target = 30;
        int phoneCounter = 1;
        for (int i = 0; i < target; i++) {
            String first = FARMER_FIRST_NAMES[i % FARMER_FIRST_NAMES.length];
            String last = FARMER_LAST_NAMES[(i * 7) % FARMER_LAST_NAMES.length];
            String username = (first + "_" + last).toLowerCase() + (i < 8 ? "" : (i + 1));
            String email = (first + "." + last + (i + 1)).toLowerCase() + "@example.com";
            String phone = "9" + String.format("%09d", phoneCounter++);
            String[] geo = STATES_DISTRICTS[i % STATES_DISTRICTS.length];

            Farmer f = new Farmer();
            f.setUsername(username);
            f.setPassword(first + "@123");
            f.setFirstName(first);
            f.setLastName(last);
            f.setPhoneNumber(phone);
            f.setEmail(email);
            f.setDateOfBirth(LocalDate.of(1965 + (i % 25), 1 + (i % 12), 1 + (i % 28)));
            f.setState(geo[0]);
            f.setDistrict(geo[1]);
            f.setCity(geo[2]);
            f.setLocationLink("https://maps.google.com/?q=" + geo[2].replace(' ', '+'));
            f.setUidNumber(String.format("%012d", 100000000000L + i));
            farmers.add(userService.registerFarmer(f));
        }
        logger.info("Seed: {} farmers created", farmers.size());
    }

    private void seedConsumers() {
        int target = 200;
        int phoneCounter = 1;
        for (int i = 0; i < target; i++) {
            String first = CONSUMER_FIRST_NAMES[i % CONSUMER_FIRST_NAMES.length];
            String last = CONSUMER_LAST_NAMES[(i * 13) % CONSUMER_LAST_NAMES.length];
            String username = (first + "_" + last).toLowerCase() + (i < 9 ? "" : "_" + (i + 1));
            String email = (first + "." + last + (i + 1)).toLowerCase() + "@example.com";
            String phone = "8" + String.format("%09d", phoneCounter++);
            String[] geo = CONSUMER_CITIES[i % CONSUMER_CITIES.length];

            Consumer c = new Consumer();
            c.setUsername(username);
            c.setPassword(first + "@123");
            c.setFirstName(first);
            c.setLastName(last);
            c.setPhoneNumber(phone);
            c.setEmail(email);
            c.setDateOfBirth(LocalDate.of(1980 + (i % 25), 1 + (i % 12), 1 + (i % 28)));
            c.setState(geo[0]);
            c.setDistrict(geo[1]);
            c.setCity(geo[2]);
            c.setLocationLink("https://maps.google.com/?q=" + geo[2].replace(' ', '+'));
            consumers.add(userService.registerConsumer(c));
        }
        logger.info("Seed: {} consumers created", consumers.size());
    }

    private void seedProducts() {
        // Each farmer gets ~17 products from the catalog -> 30 * 17 = 510 products
        int productsPerFarmer = 17;
        int catalogSize = PRODUCT_CATALOG.size();
        for (int fIdx = 0; fIdx < farmers.size(); fIdx++) {
            Farmer farmer = farmers.get(fIdx);
            for (int p = 0; p < productsPerFarmer; p++) {
                ProductTemplate tpl = PRODUCT_CATALOG.get((fIdx * 11 + p * 7) % catalogSize);
                Product product = new Product();
                product.setProductId(productIdGenerator.generateProductId());
                product.setFarmer(farmer);
                product.setProductType(tpl.type());
                product.setProductName(tpl.name());
                product.setTitle(tpl.title());
                product.setDescription(tpl.description());
                product.setWeightUnit(tpl.unit());
                product.setWeight(tpl.weight());
                product.setPrice(tpl.price() + (RNG.nextInt(11) - 5));
                product.setPickupLocation(farmer.getCity() + " Farm Hub");
                product.setState(farmer.getState());
                product.setDistrict(farmer.getDistrict());
                product.setCity(farmer.getCity());
                product.setLocationLink("https://maps.google.com/?q=" + farmer.getCity().replace(' ', '+'));
                product.setPaymentOption(tpl.paymentOption());
                product.setAvailableStock(50 + RNG.nextInt(450));
                product.setPurchaseLimit(5 + RNG.nextInt(20));
                product.setActive(true);
                product.setAdminDeleted(false);

                ProductImage image = new ProductImage();
                image.setFileName(tpl.name().replace(' ', '_') + ".svg");
                image.setContentType("image/svg+xml");
                image.setData(generateProductSvg(tpl));
                image.setDisplayOrder(0);
                product.addImage(image);

                products.add(productRepository.save(product));
            }
        }
        logger.info("Seed: {} products created (with images)", products.size());
    }

    private byte[] generateProductSvg(ProductTemplate tpl) {
        String label = tpl.name();
        if (label.length() > 18) label = label.substring(0, 16) + "...";
        String typeLabel = tpl.type();
        String svg = """
                <svg xmlns="http://www.w3.org/2000/svg" width="600" height="400" viewBox="0 0 600 400">
                  <defs>
                    <linearGradient id="g" x1="0" y1="0" x2="1" y2="1">
                      <stop offset="0%%" stop-color="%s" stop-opacity="0.95"/>
                      <stop offset="100%%" stop-color="#ffffff" stop-opacity="0.55"/>
                    </linearGradient>
                  </defs>
                  <rect width="600" height="400" fill="url(#g)"/>
                  <circle cx="300" cy="170" r="100" fill="%s" opacity="0.6"/>
                  <text x="300" y="180" text-anchor="middle" font-family="Segoe UI, Arial" font-size="42" font-weight="700" fill="#1b1b1b">%s</text>
                  <text x="300" y="240" text-anchor="middle" font-family="Segoe UI, Arial" font-size="22" fill="#333">%s</text>
                  <text x="300" y="360" text-anchor="middle" font-family="Segoe UI, Arial" font-size="16" fill="#555">Green Depo · Farm-direct</text>
                </svg>
                """.formatted(tpl.hexColor(), tpl.hexColor(), escape(label), escape(typeLabel));
        return svg.getBytes(StandardCharsets.UTF_8);
    }

    private String escape(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private void seedOrders() {
        // ~3 orders per consumer => 600+ orders
        String[] statuses = {"PENDING", "PAID", "READY_FOR_PICKUP", "COMPLETED"};
        int created = 0;
        for (Consumer c : consumers) {
            int orderCount = 1 + RNG.nextInt(4);
            for (int o = 0; o < orderCount; o++) {
                int itemCount = 1 + RNG.nextInt(3);
                Order order = new Order();
                order.setOrderNumber("ORD-" + System.nanoTime() + "-" + created);
                order.setConsumer(c);
                order.setOrderDate(LocalDateTime.now().minusDays(RNG.nextInt(60)).minusHours(RNG.nextInt(24)));
                order.setStatus(statuses[RNG.nextInt(statuses.length)]);

                double total = 0;
                for (int it = 0; it < itemCount; it++) {
                    Product p = products.get(RNG.nextInt(products.size()));
                    OrderItem oi = new OrderItem();
                    oi.setProduct(p);
                    int qty = 1 + RNG.nextInt(4);
                    oi.setQuantity(qty);
                    oi.setUnitPrice(p.getPrice());
                    oi.setTotalPrice(p.getPrice() * qty);
                    oi.setPaymentMethod(p.getPaymentOption());
                    boolean paid = "COMPLETED".equals(order.getStatus())
                            || "PAID".equals(order.getStatus())
                            || ("READY_FOR_PICKUP".equals(order.getStatus()) && "pre-pickup".equals(p.getPaymentOption()))
                            || (RNG.nextInt(3) == 0);
                    oi.setPaymentStatus(paid ? "PAID" : "PENDING");
                    order.addOrderItem(oi);
                    total += oi.getTotalPrice();
                }
                double tax = Math.round(total * 0.05 * 100.0) / 100.0;
                order.setTotalAmount(total);
                order.setTaxAmount(tax);
                order.setFinalAmount(total + tax);
                orderRepository.save(order);
                created++;
            }
        }
        logger.info("Seed: {} orders created", created);
    }

    private void seedReviews() {
        // ~2 reviews per consumer => 400+ reviews
        Map<String, Boolean> seen = new HashMap<>();
        int created = 0;
        for (Consumer c : consumers) {
            int n = 1 + RNG.nextInt(3);
            for (int i = 0; i < n; i++) {
                Product p = products.get(RNG.nextInt(products.size()));
                String key = c.getId() + ":" + p.getId();
                if (seen.containsKey(key)) continue;
                seen.put(key, true);
                int rating = 3 + RNG.nextInt(3);
                String[] comments = {
                        "Excellent quality! Will reorder.",
                        "Fresh, well-packed. Great farmer.",
                        "Worth every rupee. Highly recommended.",
                        "Good produce, fast pickup.",
                        "Authentic flavour, exactly as described.",
                        "Solid quality. Would buy again.",
                        "Decent. A bit pricey but worth it.",
                        "Crisp and fresh. Loved it."
                };
                Review r = new Review(p, c, rating, comments[RNG.nextInt(comments.length)]);
                r.setCreatedAt(LocalDateTime.now().minusDays(RNG.nextInt(45)));
                reviewRepository.save(r);
                created++;
            }
        }
        logger.info("Seed: {} reviews created", created);
    }

    private void seedWishlistItems() {
        // ~3 wishlist items per consumer => 600 items
        Map<String, Boolean> seen = new HashMap<>();
        int created = 0;
        for (Consumer c : consumers) {
            int n = 2 + RNG.nextInt(4);
            for (int i = 0; i < n; i++) {
                Product p = products.get(RNG.nextInt(products.size()));
                String key = c.getId() + ":" + p.getId();
                if (seen.containsKey(key)) continue;
                seen.put(key, true);
                wishlistRepository.save(new WishlistItem(c, p));
                created++;
            }
        }
        logger.info("Seed: {} wishlist items created", created);
    }

    private void seedCoupons() {
        coupon("WELCOME10",   "PERCENT", 10.0, 200.0,  LocalDate.now().minusDays(30), LocalDate.now().plusDays(60),  0,    "10% off your first order over ₹200");
        coupon("FRESH50",     "FLAT",    50.0, 500.0,  LocalDate.now().minusDays(7),  LocalDate.now().plusDays(30),  100,  "₹50 off orders over ₹500");
        coupon("HARVEST15",   "PERCENT", 15.0, 1000.0, LocalDate.now().minusDays(14), LocalDate.now().plusDays(45),  50,   "15% off bulk orders over ₹1000");
        coupon("MONSOON25",   "PERCENT", 25.0, 750.0,  LocalDate.now(),                LocalDate.now().plusDays(20),  200,  "Monsoon special: 25% off over ₹750");
        coupon("FESTIVE100",  "FLAT",   100.0, 1500.0, LocalDate.now(),                LocalDate.now().plusDays(45),  500,  "₹100 off festival orders over ₹1500");
        coupon("LOYAL5",      "PERCENT",  5.0, 300.0,  LocalDate.now().minusDays(60), LocalDate.now().plusDays(180), 0,    "5% off for returning customers");
        coupon("EXPIRED5",    "PERCENT",  5.0, 100.0,  LocalDate.now().minusDays(60), LocalDate.now().minusDays(30), 0,    "Expired sample coupon (for demo)");
        logger.info("Seed: {} coupons created", couponRepository.count());
    }

    private void seedInquiries() {
        // 50 inquiries
        String[] subjects = {
                "Is this organic?",
                "Pickup window?",
                "Bulk discount available?",
                "How fresh is this batch?",
                "Can you ship inter-state?",
                "Storage tips?",
                "What's the moisture content?",
                "Roast date?",
                "Pesticide-free?",
                "When is the next harvest?"
        };
        String[] bodies = {
                "Hi, can you confirm details before I place a large order? Thanks!",
                "Hello, I'd like more info on this product before purchasing.",
                "Quick question — could you share more about the source?",
                "Trying to decide between yours and another farmer's. Any details welcome."
        };
        String[] replies = {
                "Yes, certified organic. Happy to share the certificate.",
                "Pickup any day between 9 AM and 5 PM. Sundays we're closed.",
                "5% off for 25kg+, 8% for 50kg+. Just place the order.",
                "Harvested 3 days ago, batch is fresh. Reorder cycle is weekly.",
                "Sorry, we only support local pickup at the farm.",
                null
        };
        int created = 0;
        for (int i = 0; i < 50; i++) {
            Consumer c = consumers.get(RNG.nextInt(consumers.size()));
            Product p = products.get(RNG.nextInt(products.size()));
            Inquiry inq = new Inquiry(c, p.getFarmer(), p, subjects[RNG.nextInt(subjects.length)]);
            inq.setCreatedAt(LocalDateTime.now().minusDays(RNG.nextInt(20)).minusHours(RNG.nextInt(24)));
            InquiryMessage m1 = new InquiryMessage("CONSUMER", bodies[RNG.nextInt(bodies.length)]);
            m1.setCreatedAt(inq.getCreatedAt());
            inq.addMessage(m1);
            String reply = replies[RNG.nextInt(replies.length)];
            if (reply != null) {
                InquiryMessage m2 = new InquiryMessage("FARMER", reply);
                m2.setCreatedAt(inq.getCreatedAt().plusHours(2 + RNG.nextInt(8)));
                inq.addMessage(m2);
                inq.setReadByFarmer(true);
            }
            inquiryRepository.save(inq);
            created++;
        }
        logger.info("Seed: {} inquiries created", created);
    }

    private void coupon(String code, String type, double value, double minOrder,
                        LocalDate from, LocalDate until, int usageLimit, String description) {
        if (couponRepository.existsByCodeIgnoreCase(code)) return;
        Coupon c = new Coupon();
        c.setCode(code);
        c.setDiscountType(type);
        c.setDiscountValue(value);
        c.setMinOrderAmount(minOrder);
        c.setValidFrom(from);
        c.setValidUntil(until);
        c.setUsageLimit(usageLimit);
        c.setTimesUsed(0);
        c.setActive(true);
        c.setDescription(description);
        couponRepository.save(c);
    }
}

package com.omnichannel.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.omnichannel.model.entity.Account;
import com.omnichannel.model.entity.Account.AccountStatus;
import com.omnichannel.model.entity.Account.AccountType;
import com.omnichannel.model.entity.Portfolio;
import com.omnichannel.model.entity.Portfolio.PortfolioStatus;
import com.omnichannel.model.entity.Portfolio.PortfolioType;
import com.omnichannel.model.entity.User;
import com.omnichannel.model.entity.User.UserRole;
import com.omnichannel.model.entity.User.UserStatus;
import com.omnichannel.repository.AccountRepository;
import com.omnichannel.repository.PortfolioRepository;
import com.omnichannel.repository.UserRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.logging.Logger;

@Component
public class SampleDataLoader implements CommandLineRunner {

    private static final Logger logger = Logger.getLogger(SampleDataLoader.class.getName());

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private PortfolioRepository portfolioRepository;

    private final Random random = new Random();

    // Sample data arrays
    private final String[] firstNames = {
            "John", "Jane", "Michael", "Sarah", "David", "Emily", "Robert", "Lisa",
            "William", "Jennifer", "James", "Maria", "Christopher", "Patricia", "Daniel",
            "Linda", "Matthew", "Elizabeth", "Anthony", "Barbara"
    };

    private final String[] lastNames = {
            "Smith", "Johnson", "Williams", "Brown", "Jones", "Garcia", "Miller", "Davis",
            "Rodriguez", "Martinez", "Hernandez", "Lopez", "Gonzalez", "Wilson", "Anderson",
            "Thomas", "Taylor", "Moore", "Jackson", "Martin"
    };

    private final String[] currencies = { "USD", "EUR", "GBP", "JPY", "CAD", "AUD", "CHF", "SGD" };

    @Override
    public void run(String... args) throws Exception {
        logger.info("Starting sample data loading...");

        // Check if data already exists
        if (userRepository.count() > 0) {
            logger.info("Sample data already exists. Skipping data loading.");
            return;
        }

        List<User> users = new ArrayList<>();

        // Create 20 users
        for (int i = 0; i < 20; i++) {
            User user = createUser(i);
            users.add(user);
        }

        // Save all users first
        logger.info("Saving " + users.size() + " users...");
        List<User> savedUsers = userRepository.saveAll(users);

        // Create accounts and portfolios for each user
        List<Account> allAccounts = new ArrayList<>();
        List<Portfolio> allPortfolios = new ArrayList<>();

        for (User user : savedUsers) {
            // Create 5 accounts for each user
            List<Account> userAccounts = createAccountsForUser(user, 5);
            allAccounts.addAll(userAccounts);

            // Create 5 portfolios for each user
            List<Portfolio> userPortfolios = createPortfoliosForUser(user, 5);
            allPortfolios.addAll(userPortfolios);
        }

        // Save all accounts and portfolios
        logger.info("Saving " + allAccounts.size() + " accounts...");
        accountRepository.saveAll(allAccounts);

        logger.info("Saving " + allPortfolios.size() + " portfolios...");
        portfolioRepository.saveAll(allPortfolios);

        logger.info("Sample data loading completed successfully!");
        logger.info("Created " + savedUsers.size() + " users, " + allAccounts.size() + " accounts, "
                + allPortfolios.size() + " portfolios");
    }

    private User createUser(int index) {
        User user = new User();

        String firstName = firstNames[random.nextInt(firstNames.length)];
        String lastName = lastNames[random.nextInt(lastNames.length)];

        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setUserId(generateUserId(firstName, lastName, index));
        user.setEmail(generateEmail(firstName, lastName, index));
        user.setPasswordHash("$2a$10$N9qo8uLOickgx2ZMRZoMye1VtY9hKnfW8P1qZt/VJz5VzYfagtqKi"); // "password123"
        user.setPhoneNumber(generatePhoneNumber());
        user.setRole(generateRandomRole());
        user.setStatus(UserStatus.ACTIVE);

        return user;
    }

    private List<Account> createAccountsForUser(User user, int count) {
        List<Account> accounts = new ArrayList<>();
        AccountType[] accountTypes = AccountType.values();

        for (int i = 0; i < count; i++) {
            Account account = new Account();
            AccountType accountType = accountTypes[i % accountTypes.length];

            account.setAccountNumber(generateAccountNumber(accountType, user.getId(), i));
            account.setAccountName(generateAccountName(accountType, user.getFirstName()));
            account.setType(accountType);
            account.setBalance(generateRandomBalance(accountType));
            account.setAvailableBalance(account.getBalance().multiply(BigDecimal.valueOf(0.95))); // 95% available
            account.setCurrency(generateRandomCurrency());
            account.setStatus(i == 0 ? AccountStatus.ACTIVE : generateRandomAccountStatus());
            account.setUser(user);

            accounts.add(account);
        }

        return accounts;
    }

    private List<Portfolio> createPortfoliosForUser(User user, int count) {
        List<Portfolio> portfolios = new ArrayList<>();
        PortfolioType[] portfolioTypes = PortfolioType.values();

        for (int i = 0; i < count; i++) {
            Portfolio portfolio = new Portfolio();
            PortfolioType portfolioType = portfolioTypes[i % portfolioTypes.length];

            portfolio.setPortfolioName(generatePortfolioName(portfolioType, user.getFirstName(), i));
            portfolio.setDescription(generatePortfolioDescription(portfolioType));
            portfolio.setType(portfolioType);
            portfolio.setTotalCost(generatePortfolioCost(portfolioType));
            portfolio.setTotalValue(generatePortfolioValue(portfolio.getTotalCost()));
            portfolio.setTotalGainLoss(portfolio.getTotalValue().subtract(portfolio.getTotalCost()));
            portfolio.setPerformancePercentage(
                    calculatePerformancePercentage(portfolio.getTotalValue(), portfolio.getTotalCost()));
            portfolio.setCurrency(generateRandomCurrency());
            portfolio.setStatus(PortfolioStatus.ACTIVE);
            portfolio.setUser(user);

            portfolios.add(portfolio);
        }

        return portfolios;
    }

    // Helper methods for generating random data
    private String generateUserId(String firstName, String lastName, int index) {
        String baseId = (firstName.toLowerCase() + "." + lastName.toLowerCase()).replaceAll("[^a-zA-Z0-9.]", "");
        String userId = baseId + String.format("%03d", index); // Ensures at least 3 digits

        // Ensure minimum length of 5 characters
        if (userId.length() < 5) {
            userId = userId + "user" + String.format("%02d", index);
        }

        // Ensure maximum length of 20 characters
        if (userId.length() > 20) {
            userId = userId.substring(0, 17) + String.format("%03d", index);
        }

        return userId;
    }

    private String generateEmail(String firstName, String lastName, int index) {
        String[] domains = { "example.com", "test.com", "demo.com", "sample.org" };
        String domain = domains[random.nextInt(domains.length)];
        return (firstName.toLowerCase() + "." + lastName.toLowerCase() + index + "@" + domain)
                .replaceAll("[^a-zA-Z0-9.@]", "");
    }

    private String generatePhoneNumber() {
        return String.format("+1%03d%03d%04d",
                200 + random.nextInt(800),
                100 + random.nextInt(900),
                1000 + random.nextInt(9000));
    }

    private UserRole generateRandomRole() {
        UserRole[] roles = UserRole.values();
        return roles[random.nextInt(roles.length)];
    }

    private String generateAccountNumber(AccountType type, Long userId, int index) {
        String prefix;
        switch (type) {
            case SAVINGS:
                prefix = "SAV";
                break;
            case CHECKING:
                prefix = "CHK";
                break;
            case INVESTMENT:
                prefix = "INV";
                break;
            case CREDIT:
                prefix = "CRD";
                break;
            case LOAN:
                prefix = "LON";
                break;
            case FIXED_DEPOSIT:
                prefix = "FD";
                break;
            default:
                prefix = "ACC";
                break;
        }
        return String.format("%s%06d%02d", prefix, userId, index);
    }

    private String generateAccountName(AccountType type, String firstName) {
        String typeName;
        switch (type) {
            case SAVINGS:
                typeName = "Savings";
                break;
            case CHECKING:
                typeName = "Checking";
                break;
            case INVESTMENT:
                typeName = "Investment";
                break;
            case CREDIT:
                typeName = "Credit";
                break;
            case LOAN:
                typeName = "Loan";
                break;
            case FIXED_DEPOSIT:
                typeName = "Fixed Deposit";
                break;
            default:
                typeName = "General";
                break;
        }
        return firstName + "'s " + typeName + " Account";
    }

    private BigDecimal generateRandomBalance(AccountType type) {
        double min, max;
        switch (type) {
            case SAVINGS:
                min = 1000.0;
                max = 50000.0;
                break;
            case CHECKING:
                min = 500.0;
                max = 10000.0;
                break;
            case INVESTMENT:
                min = 5000.0;
                max = 100000.0;
                break;
            case CREDIT:
                min = -5000.0;
                max = 0.0;
                break;
            case LOAN:
                min = -50000.0;
                max = -1000.0;
                break;
            case FIXED_DEPOSIT:
                min = 10000.0;
                max = 100000.0;
                break;
            default:
                min = 100.0;
                max = 10000.0;
                break;
        }
        double amount = min + (max - min) * random.nextDouble();
        return BigDecimal.valueOf(amount).setScale(2, RoundingMode.HALF_UP);
    }

    private String generateRandomCurrency() {
        return currencies[random.nextInt(currencies.length)];
    }

    private AccountStatus generateRandomAccountStatus() {
        AccountStatus[] statuses = { AccountStatus.ACTIVE, AccountStatus.ACTIVE, AccountStatus.ACTIVE,
                AccountStatus.INACTIVE };
        return statuses[random.nextInt(statuses.length)];
    }

    private String generatePortfolioName(PortfolioType type, String firstName, int index) {
        String typeName;
        switch (type) {
            case EQUITY:
                typeName = "Equity";
                break;
            case BONDS:
                typeName = "Bonds";
                break;
            case MUTUAL_FUNDS:
                typeName = "Mutual Funds";
                break;
            case ETF:
                typeName = "ETF";
                break;
            case MIXED:
                typeName = "Mixed";
                break;
            case RETIREMENT:
                typeName = "Retirement";
                break;
            case SAVINGS:
                typeName = "Savings";
                break;
            default:
                typeName = "General";
                break;
        }
        return firstName + "'s " + typeName + " Portfolio " + (index + 1);
    }

    private String generatePortfolioDescription(PortfolioType type) {
        switch (type) {
            case EQUITY:
                return "A diversified equity portfolio focused on growth stocks with long-term potential.";
            case BONDS:
                return "Conservative bond portfolio providing steady income with lower risk exposure.";
            case MUTUAL_FUNDS:
                return "Professionally managed mutual fund portfolio for balanced growth and income.";
            case ETF:
                return "Exchange-traded fund portfolio offering low-cost diversification across markets.";
            case MIXED:
                return "Balanced mixed portfolio combining stocks, bonds, and other asset classes.";
            case RETIREMENT:
                return "Long-term retirement portfolio designed for capital preservation and growth.";
            case SAVINGS:
                return "Conservative savings portfolio focused on capital protection and liquidity.";
            default:
                return "General investment portfolio with diversified holdings.";
        }
    }

    private BigDecimal generatePortfolioCost(PortfolioType type) {
        double min, max;
        switch (type) {
            case EQUITY:
                min = 10000.0;
                max = 500000.0;
                break;
            case BONDS:
                min = 5000.0;
                max = 200000.0;
                break;
            case MUTUAL_FUNDS:
                min = 2000.0;
                max = 100000.0;
                break;
            case ETF:
                min = 1000.0;
                max = 50000.0;
                break;
            case MIXED:
                min = 5000.0;
                max = 300000.0;
                break;
            case RETIREMENT:
                min = 20000.0;
                max = 1000000.0;
                break;
            case SAVINGS:
                min = 1000.0;
                max = 50000.0;
                break;
            default:
                min = 1000.0;
                max = 100000.0;
                break;
        }
        double amount = min + (max - min) * random.nextDouble();
        return BigDecimal.valueOf(amount).setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal generatePortfolioValue(BigDecimal cost) {
        // Generate value between 70% and 130% of cost (some portfolios may be at loss)
        double multiplier = 0.7 + (0.6 * random.nextDouble());
        return cost.multiply(BigDecimal.valueOf(multiplier)).setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal calculatePerformancePercentage(BigDecimal totalValue, BigDecimal totalCost) {
        if (totalCost.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return totalValue.subtract(totalCost)
                .divide(totalCost, 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100))
                .setScale(2, RoundingMode.HALF_UP);
    }
}
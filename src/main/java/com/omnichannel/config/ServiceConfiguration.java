package com.omnichannel.config;

import com.omnichannel.repository.*;
import com.omnichannel.repository.impl.AccountRepositoryCustomImpl;
import com.omnichannel.service.*;
import com.omnichannel.service.impl.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ServiceConfiguration {

    // Repository dependencies
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private AccountRepository accountRepository;
    @Autowired
    private PortfolioRepository portfolioRepository;
    @Autowired
    private PendingRequestRepository pendingRequestRepository;
    @Autowired
    private ApprovalWorkflowRepository approvalWorkflowRepository;
    @Autowired
    private NotificationPreferenceRepository notificationPreferenceRepository;
    @Autowired
    private DigitalTokenPreferenceRepository digitalTokenPreferenceRepository;
    @Autowired
    private LoginPreferenceRepository loginPreferenceRepository;
    @Autowired
    private AccountRepositoryCustomImpl AccountRepositoryCustomImpl;

    @Bean
    public MakerCheckerService buildMakerCheckerService() {
        return new MakerCheckerServiceImpl(pendingRequestRepository, approvalWorkflowRepository, userRepository);
    }

    @Bean
    public UserService buildUserService() {
        return new UserServiceImpl(userRepository, buildMakerCheckerService());
    }

    @Bean
    public AccountService buildAccountService() {
        return new AccountServiceImpl(accountRepository, buildMakerCheckerService(), AccountRepositoryCustomImpl);
    }

    @Bean
    public PortfolioService buildPortfolioService() {
        return new PortfolioServiceImpl(portfolioRepository, buildMakerCheckerService());
    }

    @Bean
    public DigitalTokenPreferenceService buildDigitalTokenPreferenceService() {
        return new DigitalTokenPreferenceServiceImpl(digitalTokenPreferenceRepository, buildMakerCheckerService());
    }

    @Bean
    public LoginPreferenceService buildLoginPreferenceService() {
        return new LoginPreferenceServiceImpl(loginPreferenceRepository, buildMakerCheckerService());
    }

    @Bean
    public NotificationPreferenceService buildNotificationPreferenceService() {
        return new NotificationPreferenceServiceImpl(notificationPreferenceRepository, buildMakerCheckerService());
    }

}
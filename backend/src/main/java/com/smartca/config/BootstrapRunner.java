package com.smartca.config;

import com.smartca.entity.ServiceMaster;
import com.smartca.entity.User;
import com.smartca.enums.Role;
import com.smartca.enums.ServiceCategory;
import com.smartca.repository.ServiceMasterRepository;
import com.smartca.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class BootstrapRunner implements CommandLineRunner {

    private final AppProperties appProperties;
    private final UserRepository userRepository;
    private final ServiceMasterRepository serviceMasterRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        seedSuperAdmin();
        seedServices();
    }

    private void seedSuperAdmin() {
        AppProperties.Bootstrap.SuperAdmin cfg = appProperties.getBootstrap().getSuperAdmin();
        if (cfg == null || cfg.getEmail() == null) return;
        if (userRepository.existsByEmailIgnoreCase(cfg.getEmail())) {
            log.info("Super admin already exists: {}", cfg.getEmail());
            return;
        }
        User admin = User.builder()
                .fullName(cfg.getName())
                .email(cfg.getEmail())
                .passwordHash(passwordEncoder.encode(cfg.getPassword()))
                .role(Role.SUPER_ADMIN)
                .active(true)
                .emailVerified(true)
                .failedLoginAttempts(0)
                .build();
        userRepository.save(admin);
        log.info("Super admin created: {}", cfg.getEmail());
    }

    private void seedServices() {
        if (serviceMasterRepository.count() > 0) return;

        List<ServiceMaster> defaults = List.of(
                service("GST_FILING", "GST Filing", "Goods and Services Tax return filing", ServiceCategory.TAXATION),
                service("INCOME_TAX_RETURN", "Income Tax Return", "Individual and corporate ITR filing", ServiceCategory.TAXATION),
                service("TDS_FILING", "TDS Filing", "Tax Deducted at Source returns", ServiceCategory.TAXATION),
                service("AUDIT", "Audit", "Statutory, internal and tax audits", ServiceCategory.AUDIT),
                service("COMPLIANCE_FILING", "Compliance Filing", "ROC / MCA compliance filings", ServiceCategory.COMPLIANCE),
                service("COMPANY_REGISTRATION", "Company Registration", "Incorporation of companies / LLPs", ServiceCategory.REGISTRATION),
                service("GST_REGISTRATION", "GST Registration", "New GST registration", ServiceCategory.REGISTRATION),
                service("BOOKKEEPING", "Bookkeeping & Accounting", "Accounts maintenance and bookkeeping", ServiceCategory.ACCOUNTING),
                service("FINANCIAL_ADVISORY", "Financial Advisory", "Business and financial advisory", ServiceCategory.ADVISORY),
                service("PAYROLL", "Payroll Management", "Payroll processing & compliance", ServiceCategory.ACCOUNTING)
        );
        serviceMasterRepository.saveAll(defaults);
        log.info("Seeded {} default services", defaults.size());
    }

    private ServiceMaster service(String code, String name, String desc, ServiceCategory cat) {
        return ServiceMaster.builder()
                .code(code)
                .name(name)
                .description(desc)
                .category(cat)
                .active(true)
                .build();
    }
}

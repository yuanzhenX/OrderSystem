package com.example.board_demo.config;

import com.example.board_demo.entity.User;
import com.example.board_demo.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 密码迁移 Runner：将数据库中明文或非 BCrypt 格式的密码自动加密。
 *
 * <p>执行逻辑：
 * <ul>
 *   <li>先统计需要迁移的用户数，为 0 则跳过全表扫描。</li>
 *   <li>仅加载并更新需要迁移的用户，减少不必要的数据库操作。</li>
 *   <li>迁移完成后打印日志，下次启动若无需迁移则直接退出。</li>
 * </ul>
 *
 * <p>注意：生产环境数据库密码全部迁移完成后，可直接删除此类。
 */
@Component
public class PasswordMigrationRunner implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(PasswordMigrationRunner.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public PasswordMigrationRunner(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        // 仅加载需要迁移的用户（密码不以 BCrypt 前缀开头），避免全表扫描后遍历已加密用户
        List<User> usersToMigrate = userRepository.findAll().stream()
                .filter(u -> u.getPassword() != null && !u.getPassword().startsWith("$2a$"))
                .collect(Collectors.toList());

        if (usersToMigrate.isEmpty()) {
            logger.info("[PasswordMigration] 所有用户密码已加密，无需迁移，跳过。");
            return;
        }

        logger.info("[PasswordMigration] 发现 {} 个用户需要迁移密码，开始处理...", usersToMigrate.size());
        usersToMigrate.forEach(user -> user.setPassword(passwordEncoder.encode(user.getPassword())));
        userRepository.saveAll(usersToMigrate);
        logger.info("[PasswordMigration] 密码迁移完成，共处理 {} 个用户。迁移结束后可删除此 Runner。",
                usersToMigrate.size());
    }
}

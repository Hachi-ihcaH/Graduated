package com.graduation.config;

import com.graduation.entity.StudentProfile;
import com.graduation.entity.SysUser;
import com.graduation.repository.StudentProfileRepository;
import com.graduation.repository.SysUserRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

@Component
public class DataInitializer implements ApplicationRunner {

    private static final String ROLE_ADMIN = "ROLE_ADMIN";
    private static final String ROLE_STUDENT = "ROLE_STUDENT";

    private final SysUserRepository userRepository;
    private final StudentProfileRepository profileRepository;
    private final PasswordEncoder passwordEncoder;

    /** 20 条示例学生：密码同账号，姓名随机 */
    private static final List<String> SAMPLE_NAMES = Arrays.asList(
            "张明", "李华", "王芳", "刘洋", "陈静", "杨帆", "赵磊", "孙悦", "周杰", "吴倩",
            "郑浩", "王磊", "林晓", "黄涛", "何欣", "高阳", "徐敏", "马超", "罗斌", "梁雪"
    );

    public DataInitializer(SysUserRepository userRepository,
                           StudentProfileRepository profileRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.profileRepository = profileRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!userRepository.findByUsername("admin").isPresent()) {
            SysUser admin = new SysUser();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRole(ROLE_ADMIN);
            userRepository.save(admin);
        }

        for (int i = 1; i <= 20; i++) {
            String username = "student" + (i < 10 ? "0" + i : i);
            if (userRepository.findByUsername(username).isPresent()) {
                continue;
            }
            SysUser user = new SysUser();
            user.setUsername(username);
            user.setPassword(passwordEncoder.encode(username));
            user.setRole(ROLE_STUDENT);
            user = userRepository.save(user);

            String realName = SAMPLE_NAMES.get(i - 1);
            StudentProfile profile = new StudentProfile();
            profile.setUserId(user.getId());
            profile.setRealName(realName);
            profile.setIsVisible(true);
            profile.setGradYear(2020 + (i % 5));
            profile.setDegree(i % 3 == 0 ? "博士" : (i % 3 == 1 ? "硕士" : "本科"));
            String[] companies = {"华为", "腾讯", "阿里巴巴", "字节跳动", "清华大学", "北京大学", "某科技公司", "事业单位", "银行", "创业公司"};
            profile.setCompany(companies[i % companies.length]);
            String[] types = {"升学深造", "高校", "事业单位", "国央企", "私企", "创业", "其他"};
            profile.setCompanyType(types[i % types.length]);
            profile.setMotto(i % 4 == 0 ? "" : "行胜于言");
            profileRepository.save(profile);
        }
    }
}

package com.example.mybackend.config;

import com.example.mybackend.entity.ItemCategory;
import com.example.mybackend.entity.LostFoundItem;
import com.example.mybackend.entity.SysUser;
import com.example.mybackend.mapper.ItemCategoryMapper;
import com.example.mybackend.mapper.LostFoundItemMapper;
import com.example.mybackend.mapper.SysUserMapper;
import com.example.mybackend.util.PasswordUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * 应用启动时初始化演示数据，避免空库状态
 */
@Slf4j
@Component
public class DataInitializer implements CommandLineRunner {

    private final SysUserMapper sysUserMapper;
    private final ItemCategoryMapper itemCategoryMapper;
    private final LostFoundItemMapper lostFoundItemMapper;

    public DataInitializer(SysUserMapper sysUserMapper,
                           ItemCategoryMapper itemCategoryMapper,
                           LostFoundItemMapper lostFoundItemMapper) {
        this.sysUserMapper = sysUserMapper;
        this.itemCategoryMapper = itemCategoryMapper;
        this.lostFoundItemMapper = lostFoundItemMapper;
    }

    @Override
    public void run(String... args) {
        if (sysUserMapper.countByUsername("admin") == 0L) {
            SysUser admin = new SysUser();
            admin.setUsername("admin");
            admin.setRealName("系统管理员");
            admin.setPassword(PasswordUtil.encrypt("123456"));
            admin.setRole(1);
            sysUserMapper.insert(admin);
            log.info("已创建管理员账户: admin / 123456");
        }

        if (itemCategoryMapper.selectAll().isEmpty()) {
            String[][] categories = {
                {"电子产品", "1"},
                {"证件卡片", "2"},
                {"书籍资料", "3"},
                {"日常生活", "4"},
                {"贵重物品", "5"},
                {"其他", "6"}
            };
            for (String[] c : categories) {
                ItemCategory cat = new ItemCategory();
                cat.setCategoryName(c[0]);
                cat.setSortOrder(Integer.parseInt(c[1]));
                itemCategoryMapper.insert(cat);
            }
            log.info("已初始化物品分类数据");
        }

        if (lostFoundItemMapper.countByItem(new LostFoundItem()) == 0L) {
            SysUser admin = sysUserMapper.selectByUsername("admin");

            Object[][] items = {
                {"校园一卡通", "在图书馆三楼自习室拾到一张校园卡，卡上姓名为李明，请失主带身份证认领。", "图书馆三楼自习室", 0, 1},
                {"黑色双肩包", "在食堂门口捡到一个黑色双肩包，内有笔记本电脑一台，型号为 ThinkPad。", "第一食堂门口", 1, 0},
                {"高等数学教材", "在教学楼A栋302教室后排拾到高等数学第七版教材，封面有学生姓名。", "教学楼A栋302", 0, 2},
                {"蓝牙耳机", "在操场跑道旁捡到一盒AirPods Pro，充电仓为白色。", "操场跑道旁", 1, 1},
                {"学生证", "在行政楼前花坛边捡到一张学生证，姓名为王芳，请尽快认领。", "行政楼前花坛", 1, 0},
                {"雨伞", "大雨后在综合楼门口拾到一把透明长柄雨伞。", "综合楼门口", 1, 2},
            };

            for (Object[] row : items) {
                LostFoundItem item = new LostFoundItem();
                item.setUserId(admin.getId());
                item.setCategoryId(((Number) row[4]).longValue());
                item.setTitle((String) row[0]);
                item.setDescription((String) row[1]);
                item.setLocation((String) row[2]);
                item.setType((Integer) row[3]);
                item.setStatus(LostFoundItem.STATUS_PENDING);
                lostFoundItemMapper.insert(item);
            }
            log.info("已初始化演示物品数据");
        }
    }
}

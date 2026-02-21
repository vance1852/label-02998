package com.recipe.config;

import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.recipe.entity.Recipe;
import com.recipe.entity.RecipeIngredient;
import com.recipe.entity.RecipeStep;
import com.recipe.entity.User;
import com.recipe.mapper.RecipeIngredientMapper;
import com.recipe.mapper.RecipeMapper;
import com.recipe.mapper.RecipeStepMapper;
import com.recipe.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserMapper userMapper;
    private final RecipeMapper recipeMapper;
    private final RecipeStepMapper recipeStepMapper;
    private final RecipeIngredientMapper recipeIngredientMapper;

    @Value("${app.admin-password:123456}")
    private String adminPassword;

    @Value("${app.test-password:123456}")
    private String testPassword;

    @Override
    public void run(String... args) {
        initUser("admin", adminPassword, "管理员", 1);
        initUser("testuser", testPassword, "测试用户", 0);
        initRecipes();
    }

    private void initUser(String username, String password, String nickname, int role) {
        User user = userMapper.selectOne(
            new LambdaQueryWrapper<User>().eq(User::getUsername, username)
        );
        if (user == null) {
            user = new User();
            user.setUsername(username);
            user.setPassword(BCrypt.hashpw(password));
            user.setNickname(nickname);
            user.setRole(role);
            user.setStatus(1);
            userMapper.insert(user);
            log.info("初始化账号成功: {}", username);
        } else if (!user.getPassword().startsWith("$2a$")) {
            user.setPassword(BCrypt.hashpw(password));
            userMapper.updateById(user);
            log.info("更新账号密码: {}", username);
        }
    }

    private void initRecipes() {
        Long count = recipeMapper.selectCount(null);
        if (count > 0) {
            log.info("菜谱数据已存在({}条)，跳过初始化", count);
            return;
        }
        log.info("开始初始化菜谱数据...");

        // testuser 的 ID
        User testUser = userMapper.selectOne(
            new LambdaQueryWrapper<User>().eq(User::getUsername, "testuser")
        );
        if (testUser == null) return;
        long uid = testUser.getId();

        seedRecipe(uid, 5, "凉拌毛豆", "/images/cover_maodou.jpg",
            "夏天就是要磕毛豆，烧烤配毛豆，小龙虾配毛豆，追剧配毛豆。小贴士：煮毛豆时冷水开煮不盖锅盖保持青翠色泽。",
            "简单", 40, 320, 85,
            new String[][]{{"毛豆","400克"},{"大蒜","6-7瓣"},{"干辣椒","5-6个"},{"生抽","5-6勺"},{"醋","2-3勺"},{"盐","1勺"},{"白糖","少许"},{"香油","少许"}},
            new String[]{"把毛豆浸泡在盐水里半小时左右，泡出虫子","双手捧着毛豆可劲儿搓，搓掉浮毛","剪掉毛豆两端尖尖的部分，更入味不划嘴","剪好的毛豆反复搓洗5遍","锅里加冷水放入毛豆不盖锅盖煮15-20分钟，沥干水分","蒜切蒜泥，干辣椒切小段备用","锅中加油微热放入蒜泥和干辣椒爆香浇在毛豆上","加入生抽醋盐白糖香油搅拌均匀静置入味"});

        seedRecipe(uid, 1, "红烧肉", "/images/cover_hongshaorou.jpg",
            "经典家常红烧肉，肥而不腻入口即化。选用五花肉经过焯水炒糖色慢炖，做出色泽红亮口感软糯的红烧肉。",
            "中等", 90, 560, 130,
            new String[][]{{"五花肉","500克"},{"冰糖","30克"},{"生抽","2勺"},{"老抽","1勺"},{"料酒","2勺"},{"姜","4片"},{"葱","2根"},{"八角","2个"},{"桂皮","1小块"},{"香叶","2片"},{"盐","适量"}},
            new String[]{"五花肉切3厘米方块冷水下锅焯水加料酒姜片煮出浮沫捞出洗净","锅中放少许油加冰糖小火熬化至琥珀色","放入五花肉翻炒让每块肉裹上糖色","加入葱段姜片八角桂皮香叶翻炒出香味","倒入生抽老抽料酒翻炒均匀","加入没过肉的热水大火烧开转小火慢炖60分钟","最后大火收汁汤汁浓稠即可出锅"});

        seedRecipe(uid, 2, "番茄炒蛋", "/images/cover_fanqiechaodan.jpg",
            "国民家常菜简单快手酸甜可口。番茄的酸甜搭配鸡蛋的嫩滑是每个中国人记忆中的味道。",
            "简单", 15, 480, 110,
            new String[][]{{"番茄","2个"},{"鸡蛋","3个"},{"葱花","适量"},{"白糖","1小勺"},{"盐","适量"},{"食用油","适量"}},
            new String[]{"番茄顶部划十字刀开水烫去皮切小块","鸡蛋打入碗中加少许盐搅散","锅中多放油烧热倒入蛋液快速划散凝固后盛出","锅中留底油放入番茄块翻炒出汁水","加白糖和盐调味倒入炒好的鸡蛋翻炒均匀","撒上葱花即可出锅"});

        seedRecipe(uid, 1, "宫保鸡丁", "/images/cover_gongbaojiding.jpg",
            "川菜经典名菜鸡肉嫩滑花生酥脆麻辣鲜香。闻名中外的特色传统名菜。",
            "中等", 25, 410, 95,
            new String[][]{{"鸡胸肉","300克"},{"花生米","50克"},{"干辣椒","8个"},{"花椒","1小勺"},{"葱","2根"},{"姜","3片"},{"蒜","3瓣"},{"生抽","2勺"},{"醋","1勺"},{"白糖","1勺"},{"淀粉","1勺"},{"料酒","1勺"},{"盐","适量"}},
            new String[]{"鸡胸肉切1.5厘米丁加料酒生抽淀粉腌制15分钟","花生米小火炒熟干辣椒切段葱切段","调碗汁：生抽2勺醋1勺白糖1勺淀粉半勺水2勺混合","锅中放油烧至六成热放入鸡丁滑炒至变色盛出","锅中留底油放花椒干辣椒段小火炒出香味","放入葱姜蒜翻炒倒入鸡丁淋入碗汁快速翻炒","最后加入花生米翻炒均匀出锅"});

        seedRecipe(uid, 1, "糖醋排骨", "/images/cover_tangcupaigu.jpg",
            "色泽红亮酸甜适口肉质酥烂。糖醋味型中具有代表性的大众喜爱传统菜老少皆宜。",
            "中等", 50, 390, 100,
            new String[][]{{"小排","500克"},{"冰糖","40克"},{"香醋","3勺"},{"生抽","2勺"},{"老抽","半勺"},{"料酒","2勺"},{"姜","3片"},{"葱","2根"},{"白芝麻","适量"},{"盐","适量"}},
            new String[]{"排骨洗净剁小段冷水下锅焯水加料酒姜片煮出浮沫捞出洗净","锅中放少许油加冰糖小火熬至琥珀色","放入排骨翻炒让每块裹上糖色","加入生抽老抽料酒翻炒均匀","加入没过排骨的热水放葱段姜片大火烧开转小火炖30分钟","大火收汁汤汁浓稠时加入香醋翻炒均匀","出锅装盘撒上白芝麻"});

        seedRecipe(uid, 1, "麻婆豆腐", "/images/cover_mapodoufu.jpg",
            "川菜代表作麻辣鲜香豆腐嫩滑入味。以麻辣烫香酥嫩鲜活八字著称。",
            "简单", 20, 350, 80,
            new String[][]{{"嫩豆腐","1盒"},{"猪肉末","100克"},{"豆瓣酱","1.5勺"},{"花椒粉","1小勺"},{"辣椒粉","1小勺"},{"蒜末","适量"},{"姜末","适量"},{"葱花","适量"},{"生抽","1勺"},{"淀粉","适量"},{"盐","适量"}},
            new String[]{"嫩豆腐切2厘米方块放入加盐的开水中焯烫2分钟捞出沥干","锅中放油放入肉末炒散炒至变色","加入豆瓣酱姜末蒜末炒出红油","加入适量热水放入豆腐块轻轻推动小火煮5分钟","加入生抽辣椒粉调味用水淀粉勾芡","出锅装盘撒上花椒粉和葱花"});

        seedRecipe(uid, 2, "酸辣土豆丝", "/images/cover_suanlatudousi.jpg",
            "最经典的快手家常菜酸辣开胃清脆爽口。过水去除淀粉是保持脆爽的关键。",
            "简单", 15, 440, 90,
            new String[][]{{"土豆","2个"},{"干辣椒","5个"},{"花椒","1小勺"},{"蒜","3瓣"},{"葱","1根"},{"白醋","2勺"},{"盐","适量"},{"食用油","适量"}},
            new String[]{"土豆去皮切细丝放入清水浸泡10分钟洗去淀粉沥干","干辣椒切段蒜切片葱切葱花","锅中放油烧热放入花椒干辣椒段爆香","放入蒜片翻炒倒入土豆丝大火快炒","沿锅边淋入白醋加盐调味翻炒均匀","土豆丝断生即可出锅撒上葱花"});

        seedRecipe(uid, 6, "蛋炒饭", "/images/cover_danchaofan.jpg",
            "看似简单却最考验功力。米饭粒粒分明蛋香浓郁是深夜食堂的灵魂之作。隔夜饭是秘诀。",
            "简单", 10, 520, 120,
            new String[][]{{"隔夜米饭","1大碗"},{"鸡蛋","2个"},{"葱花","适量"},{"火腿丁","适量"},{"胡萝卜丁","适量"},{"豌豆","适量"},{"生抽","1勺"},{"盐","适量"},{"食用油","适量"}},
            new String[]{"隔夜米饭提前用手拨散鸡蛋打散备用","锅中多放油烧热倒入蛋液炒至半凝固","立即倒入米饭用锅铲压散大火翻炒让每粒米裹上蛋液","加入火腿丁胡萝卜丁豌豆翻炒均匀","沿锅边淋入生抽加盐调味大火翻炒至粒粒分明","撒入葱花翻炒几下即可出锅"});

        seedRecipe(uid, 1, "可乐鸡翅", "/images/cover_kelejichi.jpg",
            "用可乐代替冰糖烧鸡翅甜而不腻色泽诱人。做法简单零失败新手入门必学。",
            "简单", 35, 600, 140,
            new String[][]{{"鸡翅中","10个"},{"可乐","1罐330ml"},{"生抽","2勺"},{"老抽","1勺"},{"料酒","1勺"},{"姜","4片"},{"葱","2根"},{"盐","少许"},{"白芝麻","适量"}},
            new String[]{"鸡翅洗净两面各划两刀方便入味","冷水下锅焯水加料酒姜片煮出浮沫捞出","锅中放少许油放入鸡翅煎至两面金黄","加入姜片葱段翻炒出香味","倒入可乐加生抽老抽大火烧开转小火炖20分钟","大火收汁汤汁浓稠裹在鸡翅上","出锅装盘撒上白芝麻和葱花"});

        seedRecipe(uid, 2, "蒜蓉大虾", "/images/cover_suanrongxia.jpg",
            "蒜香浓郁虾肉鲜嫩Q弹。宴客必备硬菜做法简单卖相十足。",
            "简单", 20, 370, 75,
            new String[][]{{"大虾","12只"},{"大蒜","1整头"},{"粉丝","1把"},{"生抽","2勺"},{"蚝油","1勺"},{"料酒","1勺"},{"白糖","半勺"},{"葱花","适量"},{"食用油","适量"},{"盐","适量"}},
            new String[]{"大虾去虾线从背部剖开不切断展开压平粉丝提前泡软","大蒜剁成蒜蓉分成两份","锅中放油小火将一半蒜蓉炒至金黄加入生蒜蓉拌匀","加入生抽蚝油白糖盐调成蒜蓉酱","粉丝铺盘底虾摆在粉丝上每只虾放一勺蒜蓉酱","蒸锅水开后放入大火蒸8分钟","取出撒葱花淋上热油激香"});

        log.info("菜谱数据初始化完成，共{}道菜谱", recipeMapper.selectCount(null));
    }

    private void seedRecipe(long userId, long categoryId, String title, String cover,
                            String desc, String difficulty, int cookTime,
                            int viewCount, int favCount,
                            String[][] ingredients, String[] steps) {
        Recipe recipe = new Recipe();
        recipe.setUserId(userId);
        recipe.setCategoryId(categoryId);
        recipe.setTitle(title);
        recipe.setCoverImage(cover);
        recipe.setDescription(desc);
        recipe.setDifficulty(difficulty);
        recipe.setCookTime(cookTime);
        recipe.setViewCount(viewCount);
        recipe.setFavoriteCount(favCount);
        recipe.setStatus(1);
        recipeMapper.insert(recipe);

        for (String[] ing : ingredients) {
            RecipeIngredient ri = new RecipeIngredient();
            ri.setRecipeId(recipe.getId());
            ri.setName(ing[0]);
            ri.setAmount(ing[1]);
            recipeIngredientMapper.insert(ri);
        }

        for (int i = 0; i < steps.length; i++) {
            RecipeStep rs = new RecipeStep();
            rs.setRecipeId(recipe.getId());
            rs.setStepNumber(i + 1);
            rs.setDescription(steps[i]);
            recipeStepMapper.insert(rs);
        }
    }
}

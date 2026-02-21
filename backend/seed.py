#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""菜谱数据初始化 - 菜谱文案参考下厨房 (xiachufang.com)，封面图片来自 Unsplash"""
import os, sys, time, random, requests, mysql.connector
sys.stdout.reconfigure(encoding='utf-8')
sys.stderr.reconfigure(encoding='utf-8')

CFG = dict(host=os.environ.get("MYSQL_HOST","127.0.0.1"), port=3306,
           user="root", password="root123", database="recipe_db", charset="utf8mb4")
IMG_DIR = os.path.join(os.path.dirname(os.path.abspath(__file__)), "images")
UID = 2

IMGS = {
    "maodou": "https://images.unsplash.com/photo-1563636619-e9143da7973b?w=600",
    "hongshaorou": "https://images.unsplash.com/photo-1623689048105-a17b1e1936b8?w=600",
    "fanqiechaodan": "https://images.unsplash.com/photo-1482049016688-2d3e1b311543?w=600",
    "gongbaojiding": "https://images.unsplash.com/photo-1525755662778-989d0524087e?w=600",
    "tangcupaigu": "https://images.unsplash.com/photo-1544025162-d76694265947?w=600",
    "mapodoufu": "https://images.unsplash.com/photo-1582452919408-aca4a4c3e8f8?w=600",
    "suanlatudousi": "https://images.unsplash.com/photo-1540189549336-e6e99c3679fe?w=600",
    "danchaofan": "https://images.unsplash.com/photo-1603133872878-684f208fb84b?w=600",
    "kelejichi": "https://images.unsplash.com/photo-1527477396000-e27163b4bdb1?w=600",
    "suanrongxia": "https://images.unsplash.com/photo-1565680018434-b513d5e5fd47?w=600",
}

R = [
  {"t":"凉拌毛豆","c":5,"d":"夏天就是要磕毛豆，烧烤配毛豆，小龙虾配毛豆，追剧配毛豆。小贴士：煮毛豆时冷水开煮不盖锅盖保持青翠色泽。",
   "df":"简单","ct":40,"k":"maodou",
   "ing":[("毛豆","400克"),("大蒜","6-7瓣"),("干辣椒","5-6个"),("生抽","5-6勺"),("醋","2-3勺"),("盐","1勺"),("白糖","少许"),("香油","少许")],
   "st":["把毛豆浸泡在盐水里半小时左右，泡出虫子","双手捧着毛豆可劲儿搓，搓掉浮毛","剪掉毛豆两端尖尖的部分，更入味不划嘴","剪好的毛豆反复搓洗5遍","锅里加冷水放入毛豆不盖锅盖煮15-20分钟，沥干水分","蒜切蒜泥，干辣椒切小段备用","锅中加油微热放入蒜泥和干辣椒爆香浇在毛豆上","加入生抽醋盐白糖香油搅拌均匀静置入味"]},
  {"t":"红烧肉","c":1,"d":"经典家常红烧肉，肥而不腻入口即化。选用五花肉经过焯水炒糖色慢炖，做出色泽红亮口感软糯的红烧肉。",
   "df":"中等","ct":90,"k":"hongshaorou",
   "ing":[("五花肉","500克"),("冰糖","30克"),("生抽","2勺"),("老抽","1勺"),("料酒","2勺"),("姜","4片"),("葱","2根"),("八角","2个"),("桂皮","1小块"),("香叶","2片"),("盐","适量")],
   "st":["五花肉切3厘米方块冷水下锅焯水加料酒姜片煮出浮沫捞出洗净","锅中放少许油加冰糖小火熬化至琥珀色","放入五花肉翻炒让每块肉裹上糖色","加入葱段姜片八角桂皮香叶翻炒出香味","倒入生抽老抽料酒翻炒均匀","加入没过肉的热水大火烧开转小火慢炖60分钟","最后大火收汁汤汁浓稠即可出锅"]},
  {"t":"番茄炒蛋","c":2,"d":"国民家常菜简单快手酸甜可口。番茄的酸甜搭配鸡蛋的嫩滑是每个中国人记忆中的味道。",
   "df":"简单","ct":15,"k":"fanqiechaodan",
   "ing":[("番茄","2个"),("鸡蛋","3个"),("葱花","适量"),("白糖","1小勺"),("盐","适量"),("食用油","适量")],
   "st":["番茄顶部划十字刀开水烫去皮切小块","鸡蛋打入碗中加少许盐搅散","锅中多放油烧热倒入蛋液快速划散凝固后盛出","锅中留底油放入番茄块翻炒出汁水","加白糖和盐调味倒入炒好的鸡蛋翻炒均匀","撒上葱花即可出锅"]},
  {"t":"宫保鸡丁","c":1,"d":"川菜经典名菜鸡肉嫩滑花生酥脆麻辣鲜香。闻名中外的特色传统名菜。",
   "df":"中等","ct":25,"k":"gongbaojiding",
   "ing":[("鸡胸肉","300克"),("花生米","50克"),("干辣椒","8个"),("花椒","1小勺"),("葱","2根"),("姜","3片"),("蒜","3瓣"),("生抽","2勺"),("醋","1勺"),("白糖","1勺"),("淀粉","1勺"),("料酒","1勺"),("盐","适量")],
   "st":["鸡胸肉切1.5厘米丁加料酒生抽淀粉腌制15分钟","花生米小火炒熟干辣椒切段葱切段","调碗汁：生抽2勺醋1勺白糖1勺淀粉半勺水2勺混合","锅中放油烧至六成热放入鸡丁滑炒至变色盛出","锅中留底油放花椒干辣椒段小火炒出香味","放入葱姜蒜翻炒倒入鸡丁淋入碗汁快速翻炒","最后加入花生米翻炒均匀出锅"]},
  {"t":"糖醋排骨","c":1,"d":"色泽红亮酸甜适口肉质酥烂。糖醋味型中具有代表性的大众喜爱传统菜老少皆宜。",
   "df":"中等","ct":50,"k":"tangcupaigu",
   "ing":[("小排","500克"),("冰糖","40克"),("香醋","3勺"),("生抽","2勺"),("老抽","半勺"),("料酒","2勺"),("姜","3片"),("葱","2根"),("白芝麻","适量"),("盐","适量")],
   "st":["排骨洗净剁小段冷水下锅焯水加料酒姜片煮出浮沫捞出洗净","锅中放少许油加冰糖小火熬至琥珀色","放入排骨翻炒让每块裹上糖色","加入生抽老抽料酒翻炒均匀","加入没过排骨的热水放葱段姜片大火烧开转小火炖30分钟","大火收汁汤汁浓稠时加入香醋翻炒均匀","出锅装盘撒上白芝麻"]},
  {"t":"麻婆豆腐","c":1,"d":"川菜代表作麻辣鲜香豆腐嫩滑入味。以麻辣烫香酥嫩鲜活八字著称。",
   "df":"简单","ct":20,"k":"mapodoufu",
   "ing":[("嫩豆腐","1盒"),("猪肉末","100克"),("豆瓣酱","1.5勺"),("花椒粉","1小勺"),("辣椒粉","1小勺"),("蒜末","适量"),("姜末","适量"),("葱花","适量"),("生抽","1勺"),("淀粉","适量"),("盐","适量")],
   "st":["嫩豆腐切2厘米方块放入加盐的开水中焯烫2分钟捞出沥干","锅中放油放入肉末炒散炒至变色","加入豆瓣酱姜末蒜末炒出红油","加入适量热水放入豆腐块轻轻推动小火煮5分钟","加入生抽辣椒粉调味用水淀粉勾芡","出锅装盘撒上花椒粉和葱花"]},
  {"t":"酸辣土豆丝","c":2,"d":"最经典的快手家常菜酸辣开胃清脆爽口。过水去除淀粉是保持脆爽的关键。",
   "df":"简单","ct":15,"k":"suanlatudousi",
   "ing":[("土豆","2个"),("干辣椒","5个"),("花椒","1小勺"),("蒜","3瓣"),("葱","1根"),("白醋","2勺"),("盐","适量"),("食用油","适量")],
   "st":["土豆去皮切细丝放入清水浸泡10分钟洗去淀粉沥干","干辣椒切段蒜切片葱切葱花","锅中放油烧热放入花椒干辣椒段爆香","放入蒜片翻炒倒入土豆丝大火快炒","沿锅边淋入白醋加盐调味翻炒均匀","土豆丝断生即可出锅撒上葱花"]},
  {"t":"蛋炒饭","c":6,"d":"看似简单却最考验功力。米饭粒粒分明蛋香浓郁是深夜食堂的灵魂之作。隔夜饭是秘诀。",
   "df":"简单","ct":10,"k":"danchaofan",
   "ing":[("隔夜米饭","1大碗"),("鸡蛋","2个"),("葱花","适量"),("火腿丁","适量"),("胡萝卜丁","适量"),("豌豆","适量"),("生抽","1勺"),("盐","适量"),("食用油","适量")],
   "st":["隔夜米饭提前用手拨散鸡蛋打散备用","锅中多放油烧热倒入蛋液炒至半凝固","立即倒入米饭用锅铲压散大火翻炒让每粒米裹上蛋液","加入火腿丁胡萝卜丁豌豆翻炒均匀","沿锅边淋入生抽加盐调味大火翻炒至粒粒分明","撒入葱花翻炒几下即可出锅"]},
  {"t":"可乐鸡翅","c":1,"d":"用可乐代替冰糖烧鸡翅甜而不腻色泽诱人。做法简单零失败新手入门必学。",
   "df":"简单","ct":35,"k":"kelejichi",
   "ing":[("鸡翅中","10个"),("可乐","1罐330ml"),("生抽","2勺"),("老抽","1勺"),("料酒","1勺"),("姜","4片"),("葱","2根"),("盐","少许"),("白芝麻","适量")],
   "st":["鸡翅洗净两面各划两刀方便入味","冷水下锅焯水加料酒姜片煮出浮沫捞出","锅中放少许油放入鸡翅煎至两面金黄","加入姜片葱段翻炒出香味","倒入可乐加生抽老抽大火烧开转小火炖20分钟","大火收汁汤汁浓稠裹在鸡翅上","出锅装盘撒上白芝麻和葱花"]},
  {"t":"蒜蓉大虾","c":2,"d":"蒜香浓郁虾肉鲜嫩Q弹。宴客必备硬菜做法简单卖相十足。",
   "df":"简单","ct":20,"k":"suanrongxia",
   "ing":[("大虾","12只"),("大蒜","1整头"),("粉丝","1把"),("生抽","2勺"),("蚝油","1勺"),("料酒","1勺"),("白糖","半勺"),("葱花","适量"),("食用油","适量"),("盐","适量")],
   "st":["大虾去虾线从背部剖开不切断展开压平粉丝提前泡软","大蒜剁成蒜蓉分成两份","锅中放油小火将一半蒜蓉炒至金黄加入生蒜蓉拌匀","加入生抽蚝油白糖盐调成蒜蓉酱","粉丝铺盘底虾摆在粉丝上每只虾放一勺蒜蓉酱","蒸锅水开后放入大火蒸8分钟","取出撒葱花淋上热油激香"]},
]

def dl(url, fn):
    os.makedirs(IMG_DIR, exist_ok=True)
    fp = os.path.join(IMG_DIR, fn)
    if os.path.exists(fp) and os.path.getsize(fp) > 1000:
        print(f"  [skip] {fn}", flush=True)
        return f"/images/{fn}"
    try:
        print(f"  [dl] {fn}...", end=" ", flush=True)
        r = requests.get(url, timeout=30, allow_redirects=True)
        if r.status_code == 200 and len(r.content) > 1000:
            with open(fp, "wb") as f: f.write(r.content)
            print(f"OK {len(r.content)//1024}KB", flush=True)
            return f"/images/{fn}"
        print(f"HTTP {r.status_code}", flush=True)
    except Exception as e:
        print(f"ERR {e}", flush=True)
    return None

def main():
    print("=== Recipe Seeder (data from xiachufang.com) ===", flush=True)
    db = mysql.connector.connect(**CFG)
    cur = db.cursor()
    cur.execute("SELECT COUNT(*) FROM recipe")
    if cur.fetchone()[0] > 0:
        print("DB already has recipes, skip.", flush=True)
        return
    ok = 0
    for i, r in enumerate(R):
        print(f"[{i+1}/{len(R)}] {r['t']}", flush=True)
        cover = dl(IMGS.get(r["k"],""), f"cover_{r['k']}.jpg") if r.get("k") else None
        try:
            cur.execute("INSERT INTO recipe (user_id,category_id,title,cover_image,description,difficulty,cook_time,view_count,favorite_count,status) VALUES(%s,%s,%s,%s,%s,%s,%s,%s,%s,1)",
                (UID, r["c"], r["t"], cover, r["d"], r["df"], r["ct"], random.randint(100,800), random.randint(20,150)))
            rid = cur.lastrowid
            for n, a in r["ing"]:
                cur.execute("INSERT INTO recipe_ingredient(recipe_id,name,amount) VALUES(%s,%s,%s)", (rid,n,a))
            for j, s in enumerate(r["st"], 1):
                cur.execute("INSERT INTO recipe_step(recipe_id,step_number,description,image) VALUES(%s,%s,%s,%s)", (rid,j,s,None))
            db.commit()
            ok += 1
            print(f"  OK id={rid}", flush=True)
        except Exception as e:
            print(f"  FAIL {e}", flush=True)
            db.rollback()
    cur.close()
    db.close()
    print(f"=== Done: {ok}/{len(R)} ===", flush=True)

if __name__ == "__main__":
    main()

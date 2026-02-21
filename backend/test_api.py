#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
菜谱网站 API 接口测试
覆盖所有 Controller 的全部接口
Usage: python test_api.py
"""
import sys, json, time, requests

sys.stdout.reconfigure(encoding="utf-8")

BASE = "http://localhost:8080"
PASS = 0
FAIL = 0
RESULTS = []

# ── helpers ──────────────────────────────────────────────
def req(method, path, token=None, data=None, params=None, expect=200):
    global PASS, FAIL
    url = BASE + path
    headers = {"Content-Type": "application/json"}
    if token:
        headers["Authorization"] = f"Bearer {token}"
    try:
        r = requests.request(method, url, headers=headers,
                             json=data, params=params, timeout=10)
        body = r.json() if r.text else {}
        code = body.get("code", r.status_code)
        ok = code == expect
    except Exception as e:
        body, code, ok = {"error": str(e)}, -1, False

    status = "PASS" if ok else "FAIL"
    if ok:
        PASS += 1
    else:
        FAIL += 1
    tag = f"[{status}]"
    print(f"  {tag} {method:6s} {path}", flush=True)
    if not ok:
        print(f"         expect={expect} got={code} body={json.dumps(body, ensure_ascii=False)[:200]}", flush=True)
    RESULTS.append((status, method, path, code))
    return body.get("data") if ok else body

def section(name):
    print(f"\n{'='*50}\n  {name}\n{'='*50}", flush=True)

# ══════════════════════════════════════════════════════════
#  1. Auth 模块
# ══════════════════════════════════════════════════════════
section("1. Auth 认证模块")

# 1.1 注册新用户
new_user = req("POST", "/api/auth/register", data={
    "username": "apitest", "password": "test123", "nickname": "API测试用户"
})
test_token = new_user.get("token") if isinstance(new_user, dict) else None

# 1.2 重复注册 (应失败)
req("POST", "/api/auth/register", data={
    "username": "apitest", "password": "test123", "nickname": "重复"
}, expect=500)

# 1.3 用户登录
login_data = req("POST", "/api/auth/login", data={
    "username": "testuser", "password": "123456"
})
user_token = login_data.get("token") if isinstance(login_data, dict) else None

# 1.4 管理员登录
admin_data = req("POST", "/api/auth/admin/login", data={
    "username": "admin", "password": "123456"
})
admin_token = admin_data.get("token") if isinstance(admin_data, dict) else None

# 1.5 错误密码登录
req("POST", "/api/auth/login", data={
    "username": "testuser", "password": "wrong"
}, expect=500)

# 1.6 获取当前用户信息 (需认证)
req("GET", "/api/auth/info", token=user_token)

# 1.7 未认证访问
req("GET", "/api/auth/info", expect=401)

# ══════════════════════════════════════════════════════════
#  2. Category 分类模块
# ══════════════════════════════════════════════════════════
section("2. Category 分类模块")

# 2.1 获取分类列表 (无需认证)
categories = req("GET", "/api/category/list")

# 2.2 获取分类下的菜谱
req("GET", "/api/category/1/recipes", params={"page": 1, "size": 5})

# 2.3 获取空分类的菜谱
req("GET", "/api/category/3/recipes", params={"page": 1, "size": 5})

# ══════════════════════════════════════════════════════════
#  3. Recipe 菜谱模块
# ══════════════════════════════════════════════════════════
section("3. Recipe 菜谱模块")

# 3.1 菜谱列表 (无需认证)
recipes = req("GET", "/api/recipe/list", params={"page": 1, "size": 5})

# 3.2 菜谱列表 - 按分类筛选
req("GET", "/api/recipe/list", params={"page": 1, "size": 5, "categoryId": 1})

# 3.3 菜谱列表 - 关键词搜索
req("GET", "/api/recipe/list", params={"page": 1, "size": 5, "keyword": "红烧"})

# 3.4 菜谱详情 (无需认证)
recipe_detail = req("GET", "/api/recipe/1")

# 3.5 不存在的菜谱
req("GET", "/api/recipe/99999", expect=500)

# 3.6 热门菜谱
req("GET", "/api/recipe/hot", params={"page": 1, "size": 5})

# 3.7 搜索菜谱
req("GET", "/api/recipe/search", params={"keyword": "鸡", "page": 1, "size": 5})

# 3.8 获取用户的菜谱
req("GET", "/api/recipe/user/2", params={"page": 1, "size": 5})

# 3.9 创建菜谱 (需认证)
new_recipe = req("POST", "/api/recipe", token=user_token, data={
    "title": "测试菜谱-西红柿鸡蛋汤",
    "categoryId": 4,
    "coverImage": "/images/cover_fanqiechaodan.jpg",
    "description": "API测试创建的菜谱",
    "difficulty": "简单",
    "cookTime": 20,
    "ingredients": [
        {"name": "西红柿", "amount": "2个"},
        {"name": "鸡蛋", "amount": "2个"},
        {"name": "盐", "amount": "适量"}
    ],
    "steps": [
        {"description": "西红柿切块"},
        {"description": "鸡蛋打散"},
        {"description": "煮汤加入调味"}
    ]
})
new_recipe_id = new_recipe.get("id") if isinstance(new_recipe, dict) else None

# 3.10 未认证创建菜谱
req("POST", "/api/recipe", data={
    "title": "未认证", "categoryId": 1
}, expect=401)

# 3.11 更新菜谱
if new_recipe_id:
    req("PUT", f"/api/recipe/{new_recipe_id}", token=user_token, data={
        "title": "测试菜谱-西红柿鸡蛋汤(已更新)",
        "categoryId": 4,
        "description": "更新后的描述",
        "difficulty": "简单",
        "cookTime": 25,
        "ingredients": [
            {"name": "西红柿", "amount": "3个"},
            {"name": "鸡蛋", "amount": "3个"}
        ],
        "steps": [
            {"description": "西红柿切块"},
            {"description": "鸡蛋打散煮汤"}
        ]
    })

# 3.12 验证更新后的详情
if new_recipe_id:
    req("GET", f"/api/recipe/{new_recipe_id}")

# ══════════════════════════════════════════════════════════
#  4. Comment 评论模块
# ══════════════════════════════════════════════════════════
section("4. Comment 评论模块")

# 4.1 获取菜谱评论 (无需认证)
req("GET", "/api/comment/recipe/1", params={"page": 1, "size": 10})

# 4.2 发表评论 (需认证)
comment = req("POST", "/api/comment", token=user_token, data={
    "recipeId": 1,
    "content": "这道凉拌毛豆看起来很不错！API测试评论"
})
comment_id = comment.get("id") if isinstance(comment, dict) else None

# 4.3 再发一条评论
req("POST", "/api/comment", token=user_token, data={
    "recipeId": 1,
    "content": "第二条测试评论"
})

# 4.4 验证评论列表
comments = req("GET", "/api/comment/recipe/1", params={"page": 1, "size": 10})

# 4.5 未认证发评论
req("POST", "/api/comment", data={
    "recipeId": 1, "content": "未认证"
}, expect=401)

# 4.6 删除评论
if comment_id:
    req("DELETE", f"/api/comment/{comment_id}", token=user_token)

# ══════════════════════════════════════════════════════════
#  5. Favorite 收藏模块
# ══════════════════════════════════════════════════════════
section("5. Favorite 收藏模块")

# 5.1 收藏菜谱
req("POST", "/api/favorite/1", token=user_token)

# 5.2 收藏另一个菜谱
req("POST", "/api/favorite/2", token=user_token)

# 5.3 重复收藏 (应失败)
req("POST", "/api/favorite/1", token=user_token, expect=500)

# 5.4 获取收藏列表
favorites = req("GET", "/api/favorite/list", token=user_token, params={"page": 1, "size": 10})

# 5.5 取消收藏
req("DELETE", "/api/favorite/2", token=user_token)

# 5.6 验证取消后的列表
req("GET", "/api/favorite/list", token=user_token, params={"page": 1, "size": 10})

# 5.7 未认证收藏
req("POST", "/api/favorite/1", expect=401)

# ══════════════════════════════════════════════════════════
#  6. User 用户模块
# ══════════════════════════════════════════════════════════
section("6. User 用户模块")

# 6.1 获取用户主页 (无需认证)
req("GET", "/api/user/profile/2")

# 6.2 获取管理员主页
req("GET", "/api/user/profile/1")

# 6.3 不存在的用户
req("GET", "/api/user/profile/99999", expect=500)

# 6.4 更新个人资料
req("PUT", "/api/user/profile", token=user_token, data={
    "nickname": "测试用户(已更新)",
    "bio": "这是API测试更新的简介",
    "email": "test@example.com"
})

# 6.5 验证更新后的资料
req("GET", "/api/user/profile/2")

# 6.6 关注用户 (testuser 关注 admin)
req("POST", "/api/user/follow/1", token=user_token)

# 6.7 重复关注
req("POST", "/api/user/follow/1", token=user_token, expect=500)

# 6.8 获取关注列表
req("GET", "/api/user/following", token=user_token, params={"page": 1, "size": 10})

# 6.9 获取粉丝列表
req("GET", "/api/user/followers", token=user_token, params={"page": 1, "size": 10})

# 6.10 取消关注
req("DELETE", "/api/user/follow/1", token=user_token)

# 6.11 验证取消后的关注列表
req("GET", "/api/user/following", token=user_token, params={"page": 1, "size": 10})

# ══════════════════════════════════════════════════════════
#  7. Admin 管理后台模块
# ══════════════════════════════════════════════════════════
section("7. Admin 管理后台模块")

# 7.1 统计数据
req("GET", "/api/admin/stats", token=admin_token)

# 7.2 用户列表
req("GET", "/api/admin/user/list", token=admin_token, params={"page": 1, "size": 10})

# 7.3 用户列表 - 关键词搜索
req("GET", "/api/admin/user/list", token=admin_token, params={"page": 1, "size": 10, "keyword": "test"})

# 7.4 更新用户状态 (禁用)
req("PUT", "/api/admin/user/3/status", token=admin_token, params={"status": 0})

# 7.5 恢复用户状态
req("PUT", "/api/admin/user/3/status", token=admin_token, params={"status": 1})

# 7.5b 禁用管理员账号 (应失败)
req("PUT", "/api/admin/user/1/status", token=admin_token, params={"status": 0}, expect=500)

# 7.6 菜谱管理列表
req("GET", "/api/admin/recipe/list", token=admin_token, params={"page": 1, "size": 10})

# 7.7 菜谱管理 - 关键词搜索
req("GET", "/api/admin/recipe/list", token=admin_token, params={"page": 1, "size": 10, "keyword": "红烧"})

# 7.8 菜谱管理 - 按状态筛选
req("GET", "/api/admin/recipe/list", token=admin_token, params={"page": 1, "size": 10, "status": 1})

# 7.9 更新菜谱状态 (下架)
if new_recipe_id:
    req("PUT", f"/api/admin/recipe/{new_recipe_id}/status", token=admin_token, params={"status": 0})

# 7.10 恢复菜谱状态
if new_recipe_id:
    req("PUT", f"/api/admin/recipe/{new_recipe_id}/status", token=admin_token, params={"status": 1})

# 7.11 分类管理列表
req("GET", "/api/admin/category/list", token=admin_token, params={"page": 1, "size": 10})

# 7.12 创建分类
new_cat = req("POST", "/api/admin/category", token=admin_token, data={
    "name": "测试分类", "icon": "🧪", "sortOrder": 99
})
new_cat_id = new_cat.get("id") if isinstance(new_cat, dict) else None

# 7.13 更新分类
if new_cat_id:
    req("PUT", f"/api/admin/category/{new_cat_id}", token=admin_token, data={
        "name": "测试分类(已更新)", "icon": "✅", "sortOrder": 99
    })

# 7.14 删除分类
if new_cat_id:
    req("DELETE", f"/api/admin/category/{new_cat_id}", token=admin_token)

# 7.15 操作日志
req("GET", "/api/admin/log/list", token=admin_token, params={"page": 1, "size": 20})

# 7.16 普通用户访问管理接口 (应403)
req("GET", "/api/admin/stats", token=user_token, expect=403)

# 7.17 评论管理列表
req("GET", "/api/admin/comment/list", token=admin_token, params={"page": 1, "size": 10})

# 7.18 评论管理 - 搜索
req("GET", "/api/admin/comment/list", token=admin_token, params={"page": 1, "size": 10, "keyword": "测试"})

# 7.19 管理员删除评论 (先创建一条)
test_comment = req("POST", "/api/comment", token=user_token, data={
    "recipeId": 2, "content": "管理员删除测试评论"
})
test_comment_id = test_comment.get("id") if isinstance(test_comment, dict) else None
if test_comment_id:
    req("DELETE", f"/api/admin/comment/{test_comment_id}", token=admin_token)

# 7.17 未认证访问管理接口
req("GET", "/api/admin/stats", expect=401)

# ══════════════════════════════════════════════════════════
#  8. Upload 文件上传模块
# ══════════════════════════════════════════════════════════
section("8. Upload 文件上传模块")

# 8.1 上传图片 (需认证)
import io
fake_img = io.BytesIO(b'\x89PNG\r\n\x1a\n' + b'\x00' * 100)
try:
    headers = {"Authorization": f"Bearer {user_token}"}
    r = requests.post(f"{BASE}/api/upload", headers=headers,
                      files={"file": ("test.png", fake_img, "image/png")}, timeout=10)
    body = r.json()
    code = body.get("code", r.status_code)
    ok = code == 200 and isinstance(body.get("data"), str) and body["data"].startswith("/uploads/")
    tag = "PASS" if ok else "FAIL"
    if ok: PASS += 1
    else: FAIL += 1
    uploaded_url = body.get("data") if ok else None
    print(f"  [{tag}] POST   /api/upload", flush=True)
    if not ok:
        print(f"         expect=200+url got={code} body={json.dumps(body, ensure_ascii=False)[:200]}", flush=True)
    RESULTS.append((tag, "POST", "/api/upload", code))
except Exception as e:
    FAIL += 1
    print(f"  [FAIL] POST   /api/upload  error={e}", flush=True)
    RESULTS.append(("FAIL", "POST", "/api/upload", -1))
    uploaded_url = None

# 8.2 访问上传的文件
if uploaded_url:
    try:
        r = requests.get(f"{BASE}{uploaded_url}", timeout=5)
        ok = r.status_code == 200
        tag = "PASS" if ok else "FAIL"
        if ok: PASS += 1
        else: FAIL += 1
        print(f"  [{tag}] GET    {uploaded_url}", flush=True)
        RESULTS.append((tag, "GET", uploaded_url, r.status_code))
    except Exception as e:
        FAIL += 1
        print(f"  [FAIL] GET    {uploaded_url}  error={e}", flush=True)
        RESULTS.append(("FAIL", "GET", uploaded_url, -1))

# 8.3 未认证上传 (应401)
try:
    r = requests.post(f"{BASE}/api/upload",
                      files={"file": ("test.png", io.BytesIO(b'\x89PNG\r\n\x1a\n'), "image/png")}, timeout=10)
    body = r.json()
    code = body.get("code", r.status_code)
    ok = code == 401
    tag = "PASS" if ok else "FAIL"
    if ok: PASS += 1
    else: FAIL += 1
    print(f"  [{tag}] POST   /api/upload (未认证)", flush=True)
    if not ok:
        print(f"         expect=401 got={code}", flush=True)
    RESULTS.append((tag, "POST", "/api/upload (unauth)", code))
except Exception as e:
    FAIL += 1
    print(f"  [FAIL] POST   /api/upload (未认证)  error={e}", flush=True)
    RESULTS.append(("FAIL", "POST", "/api/upload (unauth)", -1))

# ══════════════════════════════════════════════════════════
#  9. 边界测试 & 清理
# ══════════════════════════════════════════════════════════
section("9. 边界测试 & 清理")

# 8.1 删除测试菜谱
if new_recipe_id:
    req("DELETE", f"/api/recipe/{new_recipe_id}", token=user_token)

# 8.2 验证删除后不可访问
if new_recipe_id:
    req("GET", f"/api/recipe/{new_recipe_id}", expect=500)

# 8.3 取消收藏 (清理)
req("DELETE", "/api/favorite/1", token=user_token)

# 8.4 空参数搜索
req("GET", "/api/recipe/list", params={"page": 1, "size": 0})

# 8.5 大页码
req("GET", "/api/recipe/list", params={"page": 999, "size": 10})

# 8.6 图片静态资源
try:
    r = requests.get(f"{BASE}/images/cover_maodou.jpg", timeout=5)
    ok = r.status_code == 200 and len(r.content) > 1000
    tag = "PASS" if ok else "FAIL"
    if ok: PASS += 1
    else: FAIL += 1
    print(f"  [{tag}] GET    /images/cover_maodou.jpg", flush=True)
    RESULTS.append((tag, "GET", "/images/cover_maodou.jpg", r.status_code))
except Exception as e:
    FAIL += 1
    print(f"  [FAIL] GET    /images/cover_maodou.jpg  error={e}", flush=True)
    RESULTS.append(("FAIL", "GET", "/images/cover_maodou.jpg", -1))

# ══════════════════════════════════════════════════════════
#  Summary
# ══════════════════════════════════════════════════════════
section("测试结果汇总")
total = PASS + FAIL
print(f"  总计: {total} 个测试", flush=True)
print(f"  通过: {PASS} ✅", flush=True)
print(f"  失败: {FAIL} ❌", flush=True)
print(f"  通过率: {PASS/total*100:.1f}%\n", flush=True)

if FAIL > 0:
    print("  失败的测试:", flush=True)
    for status, method, path, code in RESULTS:
        if status == "FAIL":
            print(f"    ❌ {method} {path} (code={code})", flush=True)

print(flush=True)
sys.exit(0 if FAIL == 0 else 1)

package com.base.cms;

import com.base.cms.common.constant.LockFlag;
import com.base.cms.common.constant.SystemFlag;
import com.base.cms.model.*;
import com.base.cms.repository.irepository.*;
import com.base.cms.service.IUserService;
import com.base.cms.dto.user.UserCreateRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Component
public class FullTestDataSeeder {
    private final SysUserRepository userRepository;
    private final SysRoleRepository roleRepository;
    private final SysUserRoleRepository userRoleRepository;
    private final SysPermissionRepository permissionRepository;
    private final SysRolePermissionRepository rolePermissionRepository;
    private final DictionaryRepository dictionaryRepository;
    private final DictionaryItemRepository dictionaryItemRepository;
    private final SettingRepository settingRepository;
    private final SysMenuRepository menuRepository;
    private final SysRoleMenuRepository roleMenuRepository;
    private final SysMenuButtonRepository menuButtonRepository;
    private final IUserService userService;

    @Autowired
    public FullTestDataSeeder(SysRoleRepository roleRepository, SysUserRoleRepository userRoleRepository,
            SysUserRepository userRepository, SysPermissionRepository permissionRepository,
            SysRolePermissionRepository rolePermissionRepository, DictionaryRepository dictionaryRepository,
            DictionaryItemRepository dictionaryItemRepository, SettingRepository settingRepository,
            SysMenuRepository menuRepository, SysRoleMenuRepository roleMenuRepository,
            SysMenuButtonRepository menuButtonRepository, IUserService userService) {
        this.roleRepository = roleRepository;
        this.userRoleRepository = userRoleRepository;
        this.userRepository = userRepository;
        this.permissionRepository = permissionRepository;
        this.rolePermissionRepository = rolePermissionRepository;
        this.dictionaryRepository = dictionaryRepository;
        this.dictionaryItemRepository = dictionaryItemRepository;
        this.settingRepository = settingRepository;
        this.menuRepository = menuRepository;
        this.roleMenuRepository = roleMenuRepository;
        this.menuButtonRepository = menuButtonRepository;
        this.userService = userService;
    }

    @Transactional
    public void seedAllTestData() {
        System.out.println("🚀 Bắt đầu quá trình tạo lại dữ liệu test...");

        cleanupData();

        Map<String, SysRole> createdRoles = seedRoles();
        Map<String, SysUser> createdUsers = seedUsers();
        seedUserRoles(createdUsers, createdRoles);

        // 4. Dictionaries
        // columns: name, nameEn, description, dictType, systemFlag, category
        Object[][] dictionaries = {
                { "Gender", "Gender", "Danh mục giới tính", "Gender", "0", "profile" },
                { "Status", "Status", "Danh mục trạng thái", "Status", "0", "system" },
                { "User Type", "User Type", "Danh mục loại người dùng", "User Type", "0", "profile" }
        };
        List<Dictionary> createdDicts = new ArrayList<>();
        for (Object[] d : dictionaries) {
            Dictionary dict = dictionaryRepository.findByName((String) d[0]).orElse(null);
            if (dict == null) {
                dict = new Dictionary();
                dict.setName((String) d[0]);
                dict.setNameEn((String) d[1]);
                dict.setDescription((String) d[2]);
                dict.setDictType((String) d[3]);
                dict.setSystemFlag((String) d[4]);
                dict.setCategory((String) d[5]);
                dictionaryRepository.save(dict);
                System.out.println("✅ Đã tạo dictionary: " + d[0]);
            } else {
                // Backfill category for existing dictionaries
                if (dict.getCategory() == null || dict.getCategory().isEmpty()) {
                    dict.setCategory((String) d[5]);
                    dictionaryRepository.save(dict);
                    System.out.println("✅ Đã cập nhật category cho dictionary: " + d[0]);
                } else {
                    System.out.println("⚠️  Dictionary " + d[0] + " đã tồn tại");
                }
            }
            createdDicts.add(dict);
        }
        // 5. Dictionary Items
        Object[][] dictItems = {
                { "male", "Nam", "Male", "Giới tính nam", "Gender", 1 },
                { "female", "Nữ", "Female", "Giới tính nữ", "Gender", 2 },
                { "active", "Hoạt động", "Active", "Trạng thái hoạt động", "Status", 1 },
                { "inactive", "Không hoạt động", "Inactive", "Trạng thái không hoạt động", "Status", 2 }
        };
        for (Object[] di : dictItems) {
            Optional<DictionaryItem> exist = dictionaryItemRepository.findByValueAndDictType((String) di[0],
                    (String) di[4]);
            if (exist.isEmpty()) {
                DictionaryItem item = new DictionaryItem();
                item.setValue((String) di[0]);
                item.setLabel((String) di[1]);
                item.setLabelEn((String) di[2]);
                item.setDescription((String) di[3]);
                item.setDictType((String) di[4]);
                item.setSortOrder((Integer) di[5]);
                item.setLockFlag("0");
                dictionaryItemRepository.save(item);
                System.out.println("✅ Đã tạo dictionary item: " + di[1]);
            } else {
                System.out.println("⚠️  Dictionary item " + di[1] + " đã tồn tại");
            }
        }

        // 7. Settings
        Object[][] settings = {
                { "system", "{\"appName\":\"Base BE Java\",\"version\":\"1.0.0\",\"environment\":\"development\"}" },
                { "email",
                        "{\"smtpHost\":\"smtp.gmail.com\",\"smtpPort\":587,\"smtpUser\":\"noreply@example.com\",\"smtpPass\":\"password123\"}" },
                { "financial", "{\"currency\":\"VND\",\"taxRate\":0.1,\"discountRate\":0.05}" }
        };
        for (Object[] s : settings) {
            Optional<Setting> exist = settingRepository.findByType((String) s[0]);
            if (exist.isEmpty()) {
                Setting setting = new Setting();
                setting.setType((String) s[0]);
                setting.setContentSetting((String) s[1]);
                settingRepository.save(setting);
                System.out.println("✅ Đã tạo setting: " + s[0]);
            } else {
                System.out.println("⚠️  Setting " + s[0] + " đã tồn tại");
            }
        }
        // 8. Permissions
        Object[][] permissions = {
                { "dashboard:view", "Xem bảng điều khiển" },
                { "user:manage", "Quản lý người dùng (wildcard)" },
                { "user:view", "Xem thông tin người dùng" },
                { "user:create", "Tạo người dùng mới" },
                { "user:edit", "Sửa thông tin người dùng" },
                { "user:delete", "Xóa người dùng" },

                { "role:manage", "Quản lý vai trò (wildcard)" },
                { "role:view", "Xem danh sách vai trò" },
                { "role:create", "Tạo vai trò mới" },
                { "role:update", "Sửa vai trò" },
                { "role:delete", "Xóa vai trò" },

                { "permission:manage", "Quản lý quyền hạn (wildcard)" },
                { "permission:view", "Xem danh sách quyền" },
                { "permission:create", "Tạo quyền mới" },
                { "permission:update", "Sửa quyền" },
                { "permission:delete", "Xóa quyền" },

                { "menu:manage", "Quản lý menu hệ thống (wildcard)" },
                { "menu:view", "Xem menu" },
                { "menu:create", "Tạo menu" },
                { "menu:update", "Sửa menu" },
                { "menu:delete", "Xóa menu" },

                { "dictionary:manage", "Quản lý từ điển dữ liệu (wildcard)" },
                { "dictionary:view", "Xem từ điển" },
                { "dictionary:create", "Tạo từ điển" },
                { "dictionary:update", "Sửa từ điển" },
                { "dictionary:delete", "Xóa từ điển" },

                { "setting:manage", "Quản lý cài đặt hệ thống" },

                { "article:view", "Xem danh sách bài viết" },
                { "article:create", "Tạo bài viết mới" },
                { "article:edit", "Chỉnh sửa bài viết" },
                { "article:delete", "Xóa bài viết" },
                { "article:publish", "Phê duyệt và xuất bản bài viết" },

                { "category:manage", "Quản lý chuyên mục/danh mục" },
                { "media:manage", "Quản lý tệp tin và phương tiện" },
                { "audit:view", "Xem nhật ký hệ thống (Audit Log)" },

                { "dev:seed-test-data", "Tạo lại dữ liệu test (POST /admin/dev/seed-test-data)" }
        };
        List<SysPermission> createdPerms = new ArrayList<>();
        for (Object[] p : permissions) {
            Optional<SysPermission> exist = permissionRepository.findByPermission((String) p[0]);
            SysPermission perm;
            if (exist.isEmpty()) {
                perm = new SysPermission();
                perm.setPermission((String) p[0]);
                perm.setDescription((String) p[1]);
                permissionRepository.save(perm);
                System.out.println("✅ Đã tạo permission: " + p[0]);
            } else {
                perm = exist.get();
                System.out.println("⚠️  Permission " + p[0] + " đã tồn tại");
            }
            createdPerms.add(perm);
        }
        // 9. Menus — cấu trúc phân cấp 3 nhóm root
        // Cột: name, menuType, sortOrder, visible, lockFlag, path, componentKey, icon, parentName (nullable)
        // Phải dùng tên icon chuẩn theo component của Lucide (PascalCase)
        // Thứ tự: cha phải đứng trước con để lookup parentId thành công
        Object[][] menus = {
                { "Bảng điều khiển",   "MENU", 1, 1, "0", "/dashboard",            "DashboardPage", "LayoutDashboard", null },

                { "Quản lý nội dung",  "MENU", 2, 1, "0", "/content",              "ParentLayout",  "FileText",        null },
                { "Bài viết",          "MENU", 1, 1, "0", "/content/articles",     "ArticlesPage",  "FileEdit",        "Quản lý nội dung" },
                { "Chuyên mục",        "MENU", 2, 1, "0", "/content/categories",   "CategoriesPage","List",            "Quản lý nội dung" },
                { "Thư viện media",    "MENU", 3, 1, "0", "/content/media",        "MediaPage",     "Image",           "Quản lý nội dung" },

                { "Quản trị hệ thống", "MENU", 3, 1, "0", "/system",               "ParentLayout",  "Settings2",       null },
                { "Người dùng",        "MENU", 1, 1, "0", "/users",                "UsersPage",     "Users",           "Quản trị hệ thống" },
                { "Vai trò & Quyền",   "MENU", 2, 1, "0", "/roles",                "RolesPage",     "Shield",          "Quản trị hệ thống" },
                { "Cài đặt chung",     "MENU", 3, 1, "0", "/system/settings",      "SettingsPage",  "Sliders",         "Quản trị hệ thống" },
                { "Từ điển dữ liệu",   "MENU", 4, 1, "0", "/system/dictionaries",  "DictionariesPage", "BookOpen",     "Quản trị hệ thống" },
                { "Quản lý Menu",      "MENU", 6, 1, "0", "/system/menus",          "MenusPage",        "Menu",          "Quản trị hệ thống" }
        };
        List<SysMenu> createdMenus = new ArrayList<>();
        for (Object[] m : menus) {
            String parentName = (String) m[8];
            Optional<SysMenu> exist = menuRepository.findByName((String) m[0]);
            SysMenu menu;
            if (exist.isEmpty()) {
                menu = new SysMenu();
                menu.setName((String) m[0]);
                menu.setMenuType((String) m[1]);
                menu.setSortOrder((Integer) m[2]);
                menu.setVisible(String.valueOf(m[3]));
                menu.setLockFlag(String.valueOf(m[4]));
                menu.setPath((String) m[5]);
                menu.setComponentKey((String) m[6]);
                menu.setIcon((String) m[7]);
                if (parentName != null) {
                    SysMenu parent = createdMenus.stream()
                            .filter(p -> p.getName().equals(parentName))
                            .findFirst()
                            .orElseThrow(() -> new IllegalStateException(
                                    "Parent menu '" + parentName + "' not found for child '" + m[0] + "'. Check menu array order."));
                    menu.setParentId(parent.getId());
                }
                menuRepository.save(menu);
                System.out.println("✅ Đã tạo menu: " + m[0] + (parentName != null ? " (cha: " + parentName + ")" : ""));
            } else {
                menu = exist.get();
                boolean needsUpdate = false;
                if (parentName != null && menu.getParentId() == null) {
                    SysMenu parent = createdMenus.stream()
                            .filter(p -> p.getName().equals(parentName))
                            .findFirst().orElse(null);
                    if (parent != null) {
                        menu.setParentId(parent.getId());
                        needsUpdate = true;
                        System.out.println("🔧 Back-filled parent cho: " + m[0] + " → " + parentName);
                    }
                }
                String desiredComponentKey = (String) m[6];
                if (desiredComponentKey != null && !desiredComponentKey.equals(menu.getComponentKey())) {
                    menu.setComponentKey(desiredComponentKey);
                    needsUpdate = true;
                    System.out.println("🔧 Updated componentKey cho: " + m[0] + " → " + desiredComponentKey);
                }
                String desiredPath = (String) m[5];
                if (desiredPath != null && !desiredPath.equals(menu.getPath())) {
                    menu.setPath(desiredPath);
                    needsUpdate = true;
                    System.out.println("🔧 Updated path cho: " + m[0] + " → " + desiredPath);
                }
                String desiredIcon = (String) m[7];
                if (desiredIcon != null && !desiredIcon.equals(menu.getIcon())) {
                    menu.setIcon(desiredIcon);
                    needsUpdate = true;
                    System.out.println("🔧 Updated icon cho: " + m[0] + " → " + desiredIcon);
                }
                if (needsUpdate) {
                    menuRepository.save(menu);
                } else {
                    System.out.println("⚠️  Menu " + m[0] + " đã tồn tại");
                }
            }
            createdMenus.add(menu);
        }
        // Ẩn menu "Phân quyền" nếu đã tồn tại trong DB (chức năng đã gộp vào trang Vai trò)
        menuRepository.findByName("Phân quyền").ifPresent(m -> {
            if (!"0".equals(m.getVisible())) {
                m.setVisible("0");
                menuRepository.save(m);
                System.out.println("🔧 Đã ẩn menu: Phân quyền");
            }
        });
        // 10. Role-Menu
        Object[][][] roleMenuMappings = {
                { { "ROLE_SUPER_ADMIN" },
                        { "Bảng điều khiển", "Quản lý nội dung", "Bài viết", "Chuyên mục", "Thư viện media",
                                "Quản trị hệ thống", "Người dùng", "Vai trò & Quyền",
                                "Cài đặt chung", "Từ điển dữ liệu", "Quản lý Menu" } },
                { { "ROLE_ADMIN" },
                        { "Bảng điều khiển", "Quản lý nội dung", "Bài viết", "Chuyên mục", "Thư viện media",
                                "Quản trị hệ thống", "Người dùng", "Vai trò & Quyền",
                                "Cài đặt chung", "Quản lý Menu" } },
                { { "ROLE_MODERATOR" },
                        { "Bảng điều khiển", "Quản lý nội dung", "Bài viết", "Chuyên mục", "Thư viện media" } },
                { { "ROLE_USER" }, { "Bảng điều khiển", "Quản lý nội dung", "Bài viết" } },
                { { "ROLE_PARTNER" }, { "Bảng điều khiển", "Quản lý nội dung", "Bài viết" } },
                { { "ROLE_CUSTOMER" }, { "Bảng điều khiển" } }
        };
        for (Object[][] mapping : roleMenuMappings) {
            String roleCode = (String) mapping[0][0];
            SysRole role = createdRoles.get(roleCode);
            if (role != null) {
                for (Object menuName : mapping[1]) {
                    SysMenu menu = createdMenus.stream().filter(m -> m.getName().equals(menuName)).findFirst()
                            .orElse(null);
                    if (menu != null) {
                        Optional<SysRoleMenu> exist = roleMenuRepository.findByRoleIdAndMenuId(role.getId(),
                                menu.getId());
                        if (exist.isEmpty()) {
                            SysRoleMenu rm = new SysRoleMenu();
                            rm.setRoleId(role.getId());
                            rm.setMenuId(menu.getId());
                            roleMenuRepository.save(rm);
                            System.out.println("✅ Đã gán menu " + menu.getName() + " cho role " + role.getName());
                        } else {
                            System.out.println("⚠️  Role " + role.getName() + " đã có menu " + menu.getName());
                        }
                    }
                }
            }
        }
        // 11. Role-Permission
        Object[][][] rolePermMappings = {
                { { "ROLE_SUPER_ADMIN" },
                        { "dashboard:view",
                          "user:manage", "user:view", "user:create", "user:edit", "user:delete",
                          "role:manage", "role:view", "role:create", "role:update", "role:delete",
                          "permission:manage", "permission:view", "permission:create", "permission:update", "permission:delete",
                          "menu:manage", "menu:view", "menu:create", "menu:update", "menu:delete",
                          "dictionary:manage", "dictionary:view", "dictionary:create", "dictionary:update", "dictionary:delete",
                          "setting:manage",
                          "article:view", "article:create", "article:edit", "article:delete", "article:publish",
                          "category:manage", "media:manage", "audit:view",
                          "dev:seed-test-data" } },
                { { "ROLE_ADMIN" },
                        { "dashboard:view",
                          "user:manage", "user:view", "user:create", "user:edit", "user:delete",
                          "role:manage", "role:view", "role:create", "role:update", "role:delete",
                          "permission:view",
                          "menu:manage", "menu:view", "menu:create", "menu:update", "menu:delete",
                          "dictionary:manage", "dictionary:view", "dictionary:create", "dictionary:update", "dictionary:delete",
                          "setting:manage",
                          "article:view", "article:create", "article:edit", "article:delete", "article:publish",
                          "category:manage", "media:manage" } },
                { { "ROLE_MODERATOR" },
                        { "dashboard:view",
                          "role:view", "menu:view", "dictionary:view",
                          "article:view", "article:create", "article:edit", "article:publish",
                          "category:manage", "media:manage" } },
                { { "ROLE_USER" }, { "dashboard:view", "article:view", "article:create" } },
                { { "ROLE_PARTNER" }, { "dashboard:view", "article:view", "article:create" } },
                { { "ROLE_CUSTOMER" }, { "dashboard:view" } }
        };
        for (Object[][] mapping : rolePermMappings) {
            String roleCode = (String) mapping[0][0];
            SysRole role = createdRoles.get(roleCode);
            if (role != null) {
                for (Object permName : mapping[1]) {
                    SysPermission perm = createdPerms.stream().filter(p -> p.getPermission().equals(permName))
                            .findFirst().orElse(null);
                    if (perm != null) {
                        Optional<SysRolePermission> exist = rolePermissionRepository
                                .findByRoleIdAndPermissionId(role.getId(), perm.getId());
                        if (exist.isEmpty()) {
                            SysRolePermission rp = new SysRolePermission();
                            rp.setRoleId(role.getId());
                            rp.setPermissionId(perm.getId());
                            rolePermissionRepository.save(rp);
                            System.out.println(
                                    "✅ Đã gán permission " + perm.getPermission() + " cho role " + role.getName());
                        } else {
                            System.out.println(
                                    "⚠️  Role " + role.getName() + " đã có permission " + perm.getPermission());
                        }
                    }
                }
            }
        }

        // 12. Menu Buttons (button → permission mapping cho từng trang)
        seedMenuButtons(createdMenus);

        System.out.println("\n🎉 Hoàn thành import dữ liệu test đầy đủ!");
        printLoginInfo();
    }

    private Map<String, SysRole> seedRoles() {
        System.out.println("--- 1. Seeding Roles ---");
        Map<String, SysRole> roleMap = new HashMap<>();
        String[][] roles = {
                { "Super Admin", "ROLE_SUPER_ADMIN", "Quản trị viên cấp cao nhất", "1" },
                { "Admin", "ROLE_ADMIN", "Quản trị viên", "1" },
                { "User", "ROLE_USER", "Người dùng thông thường", "0" },
                { "Moderator", "ROLE_MODERATOR", "Điều hành viên", "0" },
                { "Partner", "ROLE_PARTNER", "Đối tác", "0" },
                { "Customer", "ROLE_CUSTOMER", "Khách hàng", "0" }
        };
        for (String[] r : roles) {
            String name = r[0];
            String code = r[1];
            Optional<SysRole> existingRole = roleRepository.findByCode(code);
            SysRole role;
            if (existingRole.isEmpty()) {
                role = new SysRole();
                role.setName(name);
                role.setCode(code);
                role.setDescription(r[2]);
                role.setSystemFlag(SystemFlag.fromValue(r[3]));
                roleRepository.save(role);
                System.out.println("✅ Đã tạo role: " + name);
            } else {
                role = existingRole.get();
                System.out.println("⚠️  Role " + name + " đã tồn tại");
            }
            roleMap.put(code, role);
        }
        return roleMap;
    }

    private Map<String, SysUser> seedUsers() {
        System.out.println("--- 2. Seeding Users ---");
        Map<String, SysUser> userMap = new HashMap<>();
        Object[][] users = {
                { "admin", "admin123", "Nguyễn Văn Admin", "admin@metasol.vn", "0901234567", "NORMAL", "male", "Hà Nội",
                        "Quận Cầu Giấy" },
                { "user1", "user123", "Trần Thị Hồng", "user1@gmail.com", "0987654321", "NORMAL", "female",
                        "TP. Hồ Chí Minh", "Quận 1" },
                { "moderator1", "mod123", "Lê Quang Minh", "minh.lq@metasol.vn", "0912345678", "NORMAL", "male",
                        "Đà Nẵng", "Quận Hải Châu" },
                { "partner1", "partner123", "Công ty Giải pháp Công nghệ", "contact@partner.com", "0243123456",
                        "ROLE_PARTNER", "male", "Hải Phòng", "Quận Hồng Bàng" },
                { "customer1", "customer123", "Phạm Minh Hoàng", "hoang.pm@gmail.com", "0934567890", "ROLE_CUSTOMER",
                        "male", "Cần Thơ", "Quận Ninh Kiều" }
        };
        for (Object[] u : users) {
            String username = (String) u[0];
            Optional<SysUser> existingUser = userRepository.findByUsername(username);
            SysUser user;
            if (existingUser.isEmpty()) {
                UserCreateRequest req = new UserCreateRequest();
                req.setUsername((String) u[0]);
                req.setPassword((String) u[1]);
                req.setName((String) u[2]);
                req.setEmail((String) u[3]);
                req.setPhone((String) u[4]);
                req.setGender((String) u[6]);
                req.setProvince((String) u[7]);
                req.setWard((String) u[8]);
                req.setAvatar(null);
                req.setAddress(null);
                req.setBirthday(null);
                user = userService.createUser(req) != null ? userRepository.findByUsername(username).orElse(null)
                        : null;
                System.out.println("✅ Đã tạo user: " + username);
            } else {
                user = existingUser.get();
                System.out.println("⚠️  User " + username + " đã tồn tại");
            }
            userMap.put(username, user);
        }
        // Lock customer1 để có test case cho filter "Đã khóa"
        SysUser customer1 = userMap.get("customer1");
        if (customer1 != null && !LockFlag.LOCK.getValue().equals(customer1.getLockFlag())) {
            customer1.setLockFlag(LockFlag.LOCK.getValue());
            userRepository.save(customer1);
            System.out.println("🔒 Đã khóa user: customer1 (test filter LOCK)");
        }

        return userMap;
    }

    private void seedUserRoles(Map<String, SysUser> userMap, Map<String, SysRole> roleMap) {
        System.out.println("--- 3. Seeding User-Role relationships ---");
        Object[][] userRoles = {
                { "admin", "ROLE_SUPER_ADMIN" },
                { "user1", "ROLE_USER" },
                { "moderator1", "ROLE_MODERATOR" },
                { "partner1", "ROLE_PARTNER" },
                { "customer1", "ROLE_CUSTOMER" }
        };

        for (Object[] ur : userRoles) {
            SysUser user = userMap.get((String) ur[0]);
            SysRole role = roleMap.get((String) ur[1]);

            if (user != null && role != null) {
                Optional<SysUserRole> exist = userRoleRepository.findByUserIdAndRoleId(user.getId(), role.getId());
                if (exist.isEmpty()) {
                    SysUserRole userRole = new SysUserRole();
                    userRole.setUserId(user.getId());
                    userRole.setRoleId(role.getId());
                    userRoleRepository.save(userRole);
                    System.out.println("✅ Đã gán role " + role.getName() + " cho " + user.getUsername());
                } else {
                    System.out.println("⚠️  " + user.getUsername() + " đã có role " + role.getName());
                }
            }
        }
    }

    private void cleanupData() {
        System.out.println("🧹 Đang dọn dẹp dữ liệu cũ (Batch deletion)...");
        try {
            // Xoá các bảng mapping trước
            roleMenuRepository.deleteAllInBatch();
            rolePermissionRepository.deleteAllInBatch();
            userRoleRepository.deleteAllInBatch();
            System.out.println("   - Đã xoá role mappings");

            // Xoá master data
            menuButtonRepository.deleteAllInBatch();
            menuRepository.deleteAllInBatch();
            permissionRepository.deleteAllInBatch();
            System.out.println("   - Đã xoá menus và permissions");

            dictionaryItemRepository.deleteAllInBatch();
            dictionaryRepository.deleteAllInBatch();
            System.out.println("   - Đã xoá dictionaries");

            settingRepository.deleteAllInBatch();
            System.out.println("   - Đã xoá settings");

            userRepository.deleteAllInBatch();
            roleRepository.deleteAllInBatch();
            System.out.println("   - Đã xoá users và roles");

            System.out.println("✅ Đã dọn dẹp xong toàn bộ dữ liệu.");
        } catch (Exception e) {
            System.err.println("❌ Lỗi khi dọn dẹp dữ liệu: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void seedMenuButtons(List<SysMenu> createdMenus) {
        System.out.println("--- 12. Seeding Menu Buttons ---");
        // Format: { menuName, buttonKey, permissionCode, label, sortOrder }
        Object[][] menuButtons = {
            // Người dùng (/users)
            { "Người dùng", "create",         "user:create", "Thêm người dùng", 1 },
            { "Người dùng", "edit",            "user:edit",   "Sửa",            2 },
            { "Người dùng", "delete",          "user:delete", "Xóa",            3 },
            { "Người dùng", "import",          "user:edit",   "Import CSV",     4 },
            { "Người dùng", "export",          "user:view",   "Export CSV",     5 },
            { "Người dùng", "lock",            "user:edit",   "Khóa tài khoản", 6 },
            { "Người dùng", "reset-password",  "user:edit",   "Đặt lại mật khẩu", 7 },

            // Vai trò & Quyền (/roles)
            { "Vai trò & Quyền", "create",            "role:create", "Thêm vai trò",  1 },
            { "Vai trò & Quyền", "edit",               "role:update", "Sửa",           2 },
            { "Vai trò & Quyền", "delete",             "role:delete", "Xóa",           3 },
            { "Vai trò & Quyền", "assign-permissions", "role:manage", "Phân quyền",    4 },
            { "Vai trò & Quyền", "assign-menus",       "role:manage", "Gán menu",      5 },

            // Quản lý Menu (/system/menus)
            { "Quản lý Menu", "create",            "menu:create", "Thêm menu",  1 },
            { "Quản lý Menu", "edit",               "menu:update", "Sửa",        2 },
            { "Quản lý Menu", "delete",             "menu:delete", "Xóa",        3 },
            { "Quản lý Menu", "toggle-visibility",  "menu:update", "Ẩn/hiện",    4 },

            // Từ điển dữ liệu (/system/dictionaries)
            { "Từ điển dữ liệu", "create", "dictionary:create", "Thêm từ điển", 1 },
            { "Từ điển dữ liệu", "edit",   "dictionary:update", "Sửa",          2 },
            { "Từ điển dữ liệu", "delete", "dictionary:delete", "Xóa",          3 },
        };

        for (Object[] btn : menuButtons) {
            String menuName   = (String) btn[0];
            String buttonKey  = (String) btn[1];
            String permCode   = (String) btn[2];
            String label      = (String) btn[3];
            int    sortOrder  = (int)    btn[4];

            SysMenu menu = createdMenus.stream()
                    .filter(m -> m.getName().equals(menuName))
                    .findFirst().orElse(null);
            if (menu == null) {
                System.out.println("⚠️  Không tìm thấy menu: " + menuName + " — bỏ qua button " + buttonKey);
                continue;
            }
            if (!menuButtonRepository.existsByMenuIdAndButtonKey(menu.getId(), buttonKey)) {
                SysMenuButton button = new SysMenuButton();
                button.setMenuId(menu.getId());
                button.setButtonKey(buttonKey);
                button.setPermissionCode(permCode);
                button.setLabel(label);
                button.setSortOrder(sortOrder);
                menuButtonRepository.save(button);
                System.out.println("✅ Button [" + buttonKey + "] → " + menuName);
            } else {
                System.out.println("⚠️  Button [" + buttonKey + "] đã tồn tại cho menu: " + menuName);
            }
        }
    }

    private void printLoginInfo() {
        System.out.println("\n📋 Thông tin đăng nhập:");
        System.out.println("👤 Admin:");
        System.out.println("   Username: admin");
        System.out.println("   Password: admin123");
        System.out.println("   Role: Super Admin");
        System.out.println("\n👤 Test Users:");
        System.out.println("   Username: user1");
        System.out.println("   Password: user123");
        System.out.println("   Role: User");
        System.out.println("\n   Username: moderator1");
        System.out.println("   Password: mod123");
        System.out.println("   Role: Moderator");
        System.out.println("\n   Username: partner1");
        System.out.println("   Password: partner123");
        System.out.println("   Role: Partner");
        System.out.println("\n   Username: customer1");
        System.out.println("   Password: customer123");
        System.out.println("   Role: Customer");
        System.out.println("   ⚠️  Trạng thái: LOCKED (dùng để test filter 'Đã khóa')");
    }
}

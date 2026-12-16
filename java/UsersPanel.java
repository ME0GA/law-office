package law_office;

import javax.swing.JComboBox;

public class UsersPanel extends CrudPanel {
    public UsersPanel() {
        super("إدارة المستخدمين والصلاحيات", "users", new F[]{
            new F("كود المستخدم (PK)", "user_code", NUMBER),
            new F("اسم المستخدم", "username", TEXT),
            new F("كلمة المرور", "password", TEXT),
            new F("الاسم بالكامل", "full_name", TEXT),
            new F("نوع المستخدم", "user_type", new String[]{
                "محامي صاحب المكتب", "محامي مشارك", "مساعد قانوني", "محاسب", "سكرتارية"}),
            new F("الصلاحيات الممنوحة", "permissions", new String[]{
                "كل الصلاحيات",
                "الموكلين والجلسات والأتعاب والتقارير",
                "الموكلين والجلسات",
                "الأتعاب والتقارير",
                "عرض فقط"}),
            new F("حالة المستخدم", "status", new String[]{"فعال", "غير فعال"}),
        });
        JComboBox<?> typeBox = (JComboBox<?>) inputs[4];
        JComboBox<?> permBox = (JComboBox<?>) inputs[5];
        typeBox.addActionListener(e -> {
            Object t = typeBox.getSelectedItem();
            if ("محامي صاحب المكتب".equals(t)) {
                permBox.setSelectedItem("كل الصلاحيات");
            } else if ("محامي مشارك".equals(t)) {
                permBox.setSelectedItem("الموكلين والجلسات والأتعاب والتقارير");
            } else if ("محاسب".equals(t)) {
                permBox.setSelectedItem("الأتعاب والتقارير");
            } else {
                permBox.setSelectedItem("الموكلين والجلسات");
            }
        });
    }
}

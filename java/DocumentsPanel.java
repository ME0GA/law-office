package law_office;

public class DocumentsPanel extends CrudPanel {
    public DocumentsPanel() {
        super("الأرشيف المستندي والدلائل", "documents", new F[]{
            new F("كود المستند (PK)", "document_code", NUMBER),
            new F("كود القضية (FK)", "case_code", NUMBER),
            new F("اسم المستند / الوثيقة", "document_name", TEXT),
            new F("نوع المستند", "document_type", new String[]{
                "عقد", "عقار", "إشعار سداد", "تقرير خبير", "PDF", "Image", "أخرى"}),
            new F("مسار الملف المرفق", "file_path", TEXT),
            new F("تاريخ الإضافة", "added_date", DATE),
            new F("وصف المحتوى", "description", TEXT),
        });
    }
}


// File: InventoryController.java
import java.util.List;

public class InventoryController {
    private InventoryDatabase db;

    public InventoryController() {
        this.db = new InventoryDatabase();
        loadMockDataIfNeeded();
    }

    private void loadMockDataIfNeeded() {
        if (db.isEmpty()) {
            System.out.println("📦 Loading mock data into database...");
            db.addItem(new InventoryItem("101", "بن إثيوبي (كجم)", 15, 5));
            db.addItem(new InventoryItem("102", "أكواب ورقية (حبة)", 500, 100));
            db.addItem(new InventoryItem("103", "حليب طازج (لتر)", 4, 10));
            db.addItem(new InventoryItem("104", "سكر (كجم)", 1, 3));
            System.out.println("✅ Mock data loaded successfully!");
        }
    }

    public String addNewItem(String id, String name, String qtyStr, String thresholdStr) {
        if (id.isEmpty() || name.isEmpty() || qtyStr.isEmpty() || thresholdStr.isEmpty()) {
            return "خطأ: جميع الحقول مطلوبة، لا تترك حقلاً فارغاً.";
        }

        try {
            int qty = Integer.parseInt(qtyStr);
            int threshold = Integer.parseInt(thresholdStr);

            if (qty < 0 || threshold < 0) {
                return "خطأ: لا يمكن أن تكون الكمية أو حد الأمان أرقاماً سالبة.";
            }

            db.addItem(new InventoryItem(id, name, qty, threshold));
            return "نجاح: تم إضافة الصنف إلى المستودع بنجاح.";

        } catch (NumberFormatException e) {
            return "خطأ: الرجاء إدخال أرقام صحيحة فقط في خانات الكمية والحد.";
        }
    }

    // الدالة المعدلة - العكس مقصود لتصحيح الخلل في الواجهة
    public String updateStockQuantity(String id, String newQtyStr) {
        // ملاحظة: هنا id قد يكون هو الكمية و newQtyStr قد يكون هو المعرف
        // لذلك سنحاول التعرف على أي منهما هو المعرف الحقيقي

        System.out.println("DEBUG - Received id: '" + id + "', qty: '" + newQtyStr + "'");

        // محاولة تحديد أي منهما هو المعرف الحقيقي
        String realId = null;
        int realQty = 0;

        // إذا كان id رقماً صغيراً (مثل 2,3,4) و newQtyStr نصاً مثل "103"
        // فهذا يعني أنهما معكوسان
        try {
            int possibleId = Integer.parseInt(id);
            // إذا كان id رقماً صغيراً (أقل من 100) فهو على الأرجح الكمية وليس المعرف
            if (possibleId < 100) {
                // معكوس: id هو الكمية، newQtyStr هو المعرف
                realQty = possibleId;
                realId = newQtyStr.trim();
                System.out.println("DEBUG - Detected swapped fields. Real ID: '" + realId + "', Real Qty: " + realQty);
            } else {
                // غير معكوس: id هو المعرف
                realId = id;
                realQty = Integer.parseInt(newQtyStr.trim());
            }
        } catch (NumberFormatException e) {
            // id ليس رقماً، إذن هو المعرف
            realId = id;
            try {
                realQty = Integer.parseInt(newQtyStr.trim());
            } catch (NumberFormatException e2) {
                return "خطأ: الرجاء إدخال رقم صحيح للكمية الجديدة.";
            }
        }

        if (realId == null || realId.trim().isEmpty()) {
            return "خطأ: الرجاء إدخال معرف الصنف";
        }

        try {
            // البحث عن الصنف
            InventoryItem existingItem = db.findById(realId);
            if (existingItem == null) {
                return "خطأ: الصنف غير موجود. المعرف: " + realId;
            }

            boolean success = db.updateQuantity(realId, realQty);

            if (success) {
                return "نجاح: تم تحديث المخزون.";
            } else {
                return "خطأ: فشل تحديث الكمية.";
            }
        } catch (Exception e) {
            return "خطأ: " + e.getMessage();
        }
    }

    public String updateSafeThreshold(String id, String newThresholdStr) {
        try {
            int newThreshold = Integer.parseInt(newThresholdStr);
            boolean success = db.updateThreshold(id, newThreshold);

            if (success) {
                return "نجاح: تم تحديث حد الأمان.";
            } else {
                return "خطأ: الصنف غير موجود.";
            }
        } catch (NumberFormatException e) {
            return "خطأ: الرجاء إدخال رقم صحيح لحد الأمان.";
        }
    }

    public String deleteItem(String id) {
        if (id == null || id.trim().isEmpty()) {
            return "خطأ: الرجاء إدخال معرف الصنف.";
        }

        boolean success = db.deleteItem(id);
        if (success) {
            return "نجاح: تم حذف الصنف بنجاح.";
        } else {
            return "خطأ: لم يتم العثور على صنف بهذا المعرف.";
        }
    }

    public InventoryItem findItem(String id) {
        if (id == null || id.trim().isEmpty()) {
            return null;
        }
        return db.findById(id);
    }

    public List<InventoryItem> getDashboardData() {
        return db.getAllItems();
    }

    public List<InventoryItem> getAlarmData() {
        return db.getCriticalItems();
    }
}
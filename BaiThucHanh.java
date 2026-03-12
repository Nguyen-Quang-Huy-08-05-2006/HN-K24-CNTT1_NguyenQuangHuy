import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class BaiThucHanh {
    public static void main(String[] args) {
        ProductManager manager = new ProductManager();
        Scanner sc = new Scanner(System.in);
        boolean exit = false;

        while (!exit) {
            System.out.println("========= PRODUCT MANAGEMENT SYSTEM =========");
            System.out.println("1. Thêm sản phẩm mới");
            System.out.println("2. Hiển thị danh sách sản phẩm");
            System.out.println("3. Cập nhật số lượng theo ID");
            System.out.println("4. Xóa sản phẩm đã hết hàng");
            System.out.println("5. Thoát chương trình");
            System.out.println("=============================================");
            System.out.print("Lựa chọn của bạn: ");

            String choice = sc.nextLine().trim();
            switch (choice) {
                case "1":
                    try {
                        Product p = inputProduct(sc);
                        manager.addProduct(p);
                        System.out.println("Đã thêm sản phẩm thành công.");
                    } catch (InvalidProductException ipe) {
                        System.out.println("Lỗi: " + ipe.getMessage());
                    }
                    break;
                case "2":
                    manager.printAllProducts();
                    break;
                case "3":
                    try {
                        System.out.print("Nhập ID sản phẩm cần cập nhật: ");
                        int id = Integer.parseInt(sc.nextLine().trim());
                        System.out.print("Nhập số lượng mới: ");
                        int quantity = Integer.parseInt(sc.nextLine().trim());
                        manager.updateProductQuantity(id, quantity);
                        System.out.println("Cập nhật thành công.");
                    } catch (NumberFormatException nfe) {
                        System.out.println("Nhập số không hợp lệ.");
                    } catch (InvalidProductException ipe) {
                        System.out.println("Lỗi: " + ipe.getMessage());
                    }
                    break;
                case "4":
                    int removed = manager.removeOutOfStock();
                    if (removed > 0) {
                        System.out.println("Đã xóa các sản phẩm hết hàng.");
                    } else {
                        System.out.println("Không có sản phẩm nào hết hàng để xóa.");
                    }
                    break;
                case "5":
                    exit = true;
                    System.out.println("Kết thúc chương trình. Tạm biệt!");
                    break;
                default:
                    System.out.println("Lựa chọn không hợp lệ, vui lòng thử lại.");
            }
            System.out.println();
        }

        sc.close();
    }

    private static Product inputProduct(Scanner sc) {
        System.out.print("Nhập ID: ");
        int id = Integer.parseInt(sc.nextLine().trim());
        System.out.print("Nhập tên: ");
        String name = sc.nextLine().trim();
        System.out.print("Nhập giá: ");
        double price = Double.parseDouble(sc.nextLine().trim());
        System.out.print("Nhập số lượng: ");
        int quantity = Integer.parseInt(sc.nextLine().trim());
        System.out.print("Nhập danh mục: ");
        String category = sc.nextLine().trim();

        return new Product(id, name, price, quantity, category);
    }
}

class ProductManager {
    private final List<Product> products = new ArrayList<>();

    public void addProduct(Product product) throws InvalidProductException {
        boolean exist = products.stream().anyMatch(p -> p.getId() == product.getId());
        if (exist) {
            throw new InvalidProductException("Sản phẩm có id " + product.getId() + " đã tồn tại.");
        }
        boolean validPrice = product.getPrice() >= 0 && product.getQuantity() >= 0;
        if (!validPrice) {
            throw new InvalidProductException("Giá sản phẩm không hợp lệ");
        }
        boolean validQuantity = product.getQuantity() >= 0;
        if (!validQuantity) {
            throw new InvalidProductException("Số lượng sản phẩm ko hợp lệ");
        }
        products.add(product);
    }

    public void printAllProducts() {
        if (products.isEmpty()) {
            System.out.println("Danh sách sản phẩm trống.");
            return;
        }

        System.out.printf("%-6s %-20s %-10s %-10s %-15s%n", "ID", "Name", "Price", "Quantity", "Category");
        System.out.println("---------------------------------------------------------------------------");

        products.stream()
                .forEach(p -> System.out.printf("%-6d %-20s %-10.2f %-10d %-15s%n",
                        p.getId(), p.getName(), p.getPrice(), p.getQuantity(), p.getCategory()));
    }

    public void updateProductQuantity(int id, int newQuantity) throws InvalidProductException {
        Optional<Product> opt = products.stream().filter(p -> p.getId() == id).findFirst();
        if (!opt.isPresent()) {
            throw new InvalidProductException("Không tìm thấy sản phẩm có id " + id);
        }
        opt.get().setQuantity(newQuantity);
    }

    public int removeOutOfStock() {
        long countBefore = products.size();
        products.removeIf(p -> p.getQuantity() == 0);
        return (int) (countBefore - products.size());
    }
}

class Product {
    int ID;
    String name;
    double price;
    int quantity;
    String category;

    public Product(int ID, String name, double price, int quantity, String category) {
        this.ID = ID;
        this.name = name;
        this.price = price;
        this.quantity = quantity;
        this.category = category;
    }

    public int getId() {
        return ID;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public String getCategory() {
        return category;
    }
}

class InvalidProductException extends Exception {
    public InvalidProductException(String message) {
        super(message);
    }
}
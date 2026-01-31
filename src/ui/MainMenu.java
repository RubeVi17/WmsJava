package ui;

import models.Product;
import services.ProductService;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

public class MainMenu {
    private Scanner scanner;
    private ProductService productService;
    
    public MainMenu() {
        this.scanner = new Scanner(System.in);
        this.productService = new ProductService();
    }
    
    public void show() {
        boolean running = true;
        
        while (running) {
            printMenu();
            int option = getIntInput("Opción: ");
            
            try {
                switch (option) {
                    case 1:
                        createProduct();
                        break;
                    case 2:
                        listProducts();
                        break;
                    case 3:
                        searchProduct();
                        break;
                    case 4:
                        updateStock();
                        break;
                    case 5:
                        showLowStock();
                        break;
                    case 6:
                        deleteProduct();
                        break;
                    case 0:
                        running = false;
                        System.out.println("\n¡Hasta luego! 👋");
                        break;
                    default:
                        System.out.println("\n❌ Opción inválida");
                }
            } catch (SQLException e) {
                System.err.println("\n❌ Error: " + e.getMessage());
            } catch (Exception e) {
                System.err.println("\n❌ Error inesperado: " + e.getMessage());
                e.printStackTrace();
            }
            
            if (running) {
                System.out.println("\nPresiona ENTER para continuar...");
                scanner.nextLine();
            }
        }
    }
    
    private void printMenu() {
        clearScreen();
        System.out.println("╔════════════════════════════════════╗");
        System.out.println("║   SISTEMA DE GESTIÓN DE ALMACÉN   ║");
        System.out.println("╠════════════════════════════════════╣");
        System.out.println("║ 1. Agregar Producto                ║");
        System.out.println("║ 2. Listar Todos los Productos      ║");
        System.out.println("║ 3. Buscar Producto                 ║");
        System.out.println("║ 4. Actualizar Stock                ║");
        System.out.println("║ 5. Productos con Stock Bajo        ║");
        System.out.println("║ 6. Eliminar Producto               ║");
        System.out.println("║ 0. Salir                           ║");
        System.out.println("╚════════════════════════════════════╝");
    }
    
    private void createProduct() throws SQLException {
        System.out.println("\n=== AGREGAR PRODUCTO ===\n");
        
        String code = getStringInput("Código: ");
        
        
        String name = getStringInput("Nombre: ");
        String description = getStringInput("Descripción: ");
        BigDecimal price = getBigDecimalInput("Precio: ");
        int minStock = getIntInput("Stock mínimo: ");
        String location = getStringInput("Ubicación (opcional): ");
        
        Product product = new Product();
        product.setProductId(Integer.parseInt(code));
        product.setDescription(description);
        
        productService.create(product);
        System.out.println("\n✅ Producto creado exitosamente con ID: " + product.getId());
    }
    
    private void listProducts() throws SQLException {
        System.out.println("\n=== LISTADO DE PRODUCTOS ===\n");
        //List<Product> products = productService.findAll();
        
        
        System.out.println("┌──────┬──────────┬────────────────────────┬──────────┬───────┬───────────┐");
        System.out.println("│  ID  │  Código  │         Nombre         │  Precio  │ Stock │ Mín Stock │");
        System.out.println("├──────┼──────────┼────────────────────────┼──────────┼───────┼───────────┤");
        
        System.out.println("└──────┴──────────┴────────────────────────┴──────────┴───────┴───────────┘");
    }
    
    private void searchProduct() throws SQLException {
        System.out.println("\n=== BUSCAR PRODUCTO ===\n");
        System.out.println("1. Buscar por ID");
        System.out.println("2. Buscar por Código");
        
        int option = getIntInput("\nOpción: ");
        Product product = null;
        
        if (option == 1) {
            int id = getIntInput("ID del producto: ");
            product = productService.findById(id);
        } else if (option == 2) {
            String code = getStringInput("Código del producto: ");
        } else {
            System.out.println("❌ Opción inválida");
            return;
        }
        
        if (product == null) {
            System.out.println("\n❌ Producto no encontrado");
            return;
        }
        
        displayProductDetails(product);
    }
    
    private void updateStock() throws SQLException {
        System.out.println("\n=== ACTUALIZAR STOCK ===\n");
        
        int id = getIntInput("ID del producto: ");
        Product product = productService.findById(id);
        
        if (product == null) {
            System.out.println("\n❌ Producto no encontrado");
            return;
        }
        
        System.out.println("\nProducto: " + product.getName());
        
        System.out.println("\n1. Entrada de mercancía (+)");
        System.out.println("2. Salida de mercancía (-)");
        
        int option = getIntInput("\nOpción: ");
        int quantity = getIntInput("Cantidad: ");
        
        if (option == 2) {
            quantity = -quantity;
        }
        
        
        Product updated = productService.findById(id);
        System.out.println("\n✅ Stock actualizado: " + updated.getStatus() + " unidades");
    }
    
    private void showLowStock() throws SQLException {
        System.out.println("\n=== PRODUCTOS CON STOCK BAJO ===\n");
        
        System.out.println("⚠️  Productos que requieren reabastecimiento:\n");
        
    }
    
    private void deleteProduct() throws SQLException {
        System.out.println("\n=== ELIMINAR PRODUCTO ===\n");
        
        int id = getIntInput("ID del producto: ");
        Product product = productService.findById(id);
        
        if (product == null) {
            System.out.println("\n❌ Producto no encontrado");
            return;
        }
        
        System.out.println("\n⚠️  ¿Estás seguro de eliminar este producto?");
        displayProductDetails(product);
        
        String confirm = getStringInput("\nEscribe 'SI' para confirmar: ");
        
        if (confirm.equalsIgnoreCase("SI")) {
            productService.delete(id);
            System.out.println("\n✅ Producto eliminado exitosamente");
        } else {
            System.out.println("\n❌ Operación cancelada");
        }
    }
    
    private void displayProductDetails(Product p) {
        System.out.println("\n╔════════════════════════════════════╗");
        System.out.println("║       DETALLES DEL PRODUCTO        ║");
        System.out.println("╠════════════════════════════════════╣");
    }
    
    // Helpers
    private String getStringInput(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }
    
    private int getIntInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                int value = scanner.nextInt();
                scanner.nextLine(); // Limpiar buffer
                return value;
            } catch (Exception e) {
                System.out.println("❌ Por favor ingresa un número válido");
                scanner.nextLine(); // Limpiar buffer
            }
        }
    }
    
    private BigDecimal getBigDecimalInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                BigDecimal value = scanner.nextBigDecimal();
                scanner.nextLine(); // Limpiar buffer
                return value;
            } catch (Exception e) {
                System.out.println("❌ Por favor ingresa un número válido");
                scanner.nextLine(); // Limpiar buffer
            }
        }
    }
    
    private String truncate(String str, int maxLength) {
        if (str == null) return "";
        return str.length() > maxLength ? str.substring(0, maxLength - 3) + "..." : str;
    }
    
    private void clearScreen() {
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }
}
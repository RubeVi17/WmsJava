# 📦 Sistema de Gestión de Almacén (WMS)

Sistema de gestión de inventario desarrollado en Java con interfaz gráfica Swing. Proyecto educativo para aprender programación orientada a objetos, manejo de bases de datos y desarrollo de interfaces gráficas.

## 🚀 Características

- ✅ Gestión completa de productos (CRUD)
- ✅ Control de entradas y salidas de inventario
- ✅ Múltiples bodegas
- ✅ Búsqueda de productos en tiempo real
- ✅ Historial de movimientos
- ✅ Reportes y gráficas estadísticas
- ✅ Interfaz gráfica moderna con FlatLaf

## 🛠️ Tecnologías

- **Java 17+**
- **MySQL 8.0+**
- **Swing** (GUI)
- **JDBC** (Conexión a BD)
- **JFreeChart** (Gráficas)
- **FlatLaf** (Look & Feel)

## 📋 Requisitos

- JDK 17 o superior
- MySQL Server 8.0+

## 📁 Estructura del Proyecto
```
InventorySystem/
├── src/
│   ├── models/          # Entidades de BD
│   ├── dto/             # Data Transfer Objects
│   ├── services/        # Lógica de negocio
│   ├── ui/              # Interfaces gráficas
│   │   └── components/  # Componentes reutilizables
│   ├── database/        # Conexión a BD
│   └── Main.java
├── lib/                 # Librerías externas (.jar)
├── db/                  # Scripts SQL
└── README.md
```

## 📊 Base de Datos

**Tablas principales:**
- `products` - Catálogo de productos
- `warehouses_logs` - Registro de movimientos
- `warehouses` - Catálogo de bodegas

## 🎯 Funcionalidades

### Gestión de Productos
- Crear, editar y eliminar productos
- Búsqueda en tiempo real
- Control de stock mínimo

### Movimientos de Inventario
- Registrar entradas de mercancía
- Registrar salidas de mercancía
- Validación de stock disponible
- Historial de movimientos

### Reportes
- Movimientos por día (desglosado por producto)
- Top 10 productos más activos
- Stock actual por producto
- Distribución entradas vs salidas
- Movimientos por bodega

## 📚 Aprendizajes

Este proyecto fue desarrollado como ejercicio de aprendizaje para:
- Programación orientada a objetos en Java
- Patrones de diseño (DAO, DTO, MVC)
- Manejo de bases de datos con JDBC
- Desarrollo de interfaces gráficas con Swing
- Generación de reportes y gráficas
- Gestión de proyectos Java

---

⭐ Si te gustó este proyecto, dale una estrella en GitHub!
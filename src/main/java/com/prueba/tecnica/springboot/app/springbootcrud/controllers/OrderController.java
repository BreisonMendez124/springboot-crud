package com.prueba.tecnica.springboot.app.springbootcrud.controllers;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.prueba.tecnica.springboot.app.springbootcrud.entities.Order;
import com.prueba.tecnica.springboot.app.springbootcrud.entities.OrderItem;
import com.prueba.tecnica.springboot.app.springbootcrud.entities.Product;
import com.prueba.tecnica.springboot.app.springbootcrud.entities.User;
import com.prueba.tecnica.springboot.app.springbootcrud.services.OrderService;
import com.prueba.tecnica.springboot.app.springbootcrud.services.ProductService;
import com.prueba.tecnica.springboot.app.springbootcrud.services.UserService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

@RestController
@CrossOrigin(origins="http://localhost:4200", originPatterns = "*")
@RequestMapping("/api/pedidos")
@Tag(name = "Pedidos", description = "Operaciones para crear y consultar pedidos del usuario autenticado")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private UserService userService;

    @Autowired
    private ProductService productService;

    // Clase DTO para recibir items del pedido
    public static class OrderItemRequest {
        @NotNull(message = "El producto es obligatorio")
        @Schema(description = "ID del producto a agregar")
        private Long productId;
        
        @Min(value = 1, message = "La cantidad debe ser al menos 1")
        @Schema(description = "Cantidad del producto", minimum = "1")
        private Integer quantity;

        public Long getProductId() {
            return productId;
        }

        public void setProductId(Long productId) {
            this.productId = productId;
        }

        public Integer getQuantity() {
            return quantity;
        }

        public void setQuantity(Integer quantity) {
            this.quantity = quantity;
        }
    }

    // Clase DTO para crear pedido
    public static class CreateOrderRequest {
        @NotNull(message = "Los items del pedido son obligatorios")
        @Schema(description = "Lista de items del pedido")
        private List<OrderItemRequest> items;

        public List<OrderItemRequest> getItems() {
            return items;
        }

        public void setItems(List<OrderItemRequest> items) {
            this.items = items;
        }
    }

    @PostMapping
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Crear pedido", description = "Crea un pedido para el usuario autenticado con los productos y cantidades indicadas")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Pedido creado", content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "400", description = "Datos inválidos"),
        @ApiResponse(responseCode = "401", description = "No autenticado"),
        @ApiResponse(responseCode = "404", description = "Usuario o producto no encontrado")
    })
    public ResponseEntity<?> createOrder(@Valid @RequestBody CreateOrderRequest request, BindingResult result) {
        
        if (result.hasErrors()) {
            return validation(result);
        }

        try {
            // Obtener usuario autenticado
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String username = authentication.getName();
            
            // Buscar usuario por username
            Optional<User> userOptional = userService.findByUsername(username);
            if (!userOptional.isPresent()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Usuario no encontrado"));
            }
            
            User user = userOptional.get();
            
            // Crear el pedido para el usuario
            Order order = orderService.createOrderForUser(user);
            
            // Agregar items al pedido
            for (OrderItemRequest itemRequest : request.getItems()) {
                Optional<Product> productOptional = productService.findById(itemRequest.getProductId());
                if (!productOptional.isPresent()) {
                    return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "Producto con ID " + itemRequest.getProductId() + " no encontrado"));
                }
                
                Product product = productOptional.get();
                orderService.addProductToOrder(order.getId(), product, itemRequest.getQuantity());
            }
            
            // Obtener el pedido completo con items y productos
            Optional<Order> orderWithDetails = orderService.findByIdWithItemsAndProducts(order.getId());
            
            return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of(
                    "mensaje", "Pedido creado exitosamente",
                    "pedido", orderWithDetails.get()
                ));
                
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "Error al crear el pedido: " + e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Obtener pedido", description = "Obtiene el detalle de un pedido del usuario autenticado")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Pedido encontrado"),
        @ApiResponse(responseCode = "403", description = "Pedido no pertenece al usuario"),
        @ApiResponse(responseCode = "404", description = "Pedido no encontrado")
    })
    public ResponseEntity<?> getOrder(@PathVariable Long id) {
        
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String username = authentication.getName();
            
            // Buscar el pedido con todos los detalles
            Optional<Order> orderOptional = orderService.findByIdWithItemsAndProducts(id);
            
            if (!orderOptional.isPresent()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Pedido no encontrado"));
            }
            
            Order order = orderOptional.get();
            
            // Verificar que el pedido pertenezca al usuario autenticado
            if (!order.getUser().getUsername().equals(username)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "No tienes permiso para ver este pedido"));
            }
            
            return ResponseEntity.ok(order);
            
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "Error al obtener el pedido: " + e.getMessage()));
        }
    }

    @GetMapping("/mis-pedidos")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Mis pedidos", description = "Lista los pedidos del usuario autenticado")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Listado de pedidos")
    })
    public ResponseEntity<?> getMyOrders() {
        
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String username = authentication.getName();
            
            // Buscar usuario por username
            Optional<User> userOptional = userService.findByUsername(username);
            if (!userOptional.isPresent()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Usuario no encontrado"));
            }
            
            User user = userOptional.get();
            
            // Obtener pedidos del usuario con items y productos
            List<Order> orders = orderService.findByUserIdWithItemsAndProducts(user.getId());
            
            return ResponseEntity.ok(Map.of(
                "pedidos", orders,
                "total", orders.size()
            ));
            
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "Error al obtener los pedidos: " + e.getMessage()));
        }
    }

    private ResponseEntity<?> validation(BindingResult result) {
        Map<String, String> errors = new HashMap<>();
        result.getFieldErrors().forEach(err -> {
            errors.put(err.getField(), "El campo " + err.getField() + " " + err.getDefaultMessage());
        });
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errors);
    }
}
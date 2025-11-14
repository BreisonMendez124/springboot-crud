# Guía de uso de los endpoints de pedidos con JWT

## Endpoints creados:

### 1. POST /api/pedidos - Crear pedido para usuario autenticado
**Headers requeridos:**
```
Authorization: Bearer {token_jwt}
Content-Type: application/json
```

**Body ejemplo:**
```json
{
    "items": [
        {
            "productId": 1,
            "quantity": 2
        },
        {
            "productId": 2,
            "quantity": 1
        }
    ]
}
```

**Respuesta exitosa (201):**
```json
{
    "mensaje": "Pedido creado exitosamente",
    "pedido": {
        "id": 1,
        "user": {...},
        "items": [...],
        "orderDate": "2024-01-15T10:30:00",
        "status": "PENDING",
        "total": 1500
    }
}
```

### 2. GET /api/pedidos/{id} - Obtener detalle de un pedido
**Headers requeridos:**
```
Authorization: Bearer {token_jwt}
```

**Respuesta exitosa (200):**
```json
{
    "id": 1,
    "user": {...},
    "items": [
        {
            "id": 1,
            "product": {...},
            "quantity": 2,
            "unitPrice": 500,
            "totalPrice": 1000
        }
    ],
    "orderDate": "2024-01-15T10:30:00",
    "status": "PENDING",
    "total": 1500
}
```

### 3. GET /api/pedidos/mis-pedidos - Listar pedidos del usuario autenticado
**Headers requeridos:**
```
Authorization: Bearer {token_jwt}
```

**Respuesta exitosa (200):**
```json
{
    "pedidos": [
        {
            "id": 1,
            "user": {...},
            "items": [...],
            "orderDate": "2024-01-15T10:30:00",
            "status": "PENDING",
            "total": 1500
        }
    ],
    "total": 1
}
```

## Características implementadas:

1. **Seguridad JWT**: Todos los endpoints requieren autenticación con JWT
2. **Usuario autenticado**: Se obtiene el usuario del token JWT automáticamente
3. **Validación de propiedad**: Los usuarios solo pueden ver sus propios pedidos
4. **Cálculo automático del total**: El total se calcula automáticamente al crear el pedido
5. **Carga de relaciones**: Los pedidos incluyen usuario, items y productos

## Errores comunes:

- **401 Unauthorized**: Token JWT no válido o expirado
- **403 Forbidden**: El pedido no pertenece al usuario autenticado
- **404 Not Found**: Pedido o producto no encontrado
- **400 Bad Request**: Datos de entrada inválidos
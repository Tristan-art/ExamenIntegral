package com.isil.edu.pe.spedidos.controller;

import com.isil.edu.pe.spedidos.client.supervision.SupervisionApiException;
import com.isil.edu.pe.spedidos.client.supervision.SupervisionGatewayClient;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/supervision/pedidos")
public class SupervisionPedidoController {

    private final SupervisionGatewayClient supervisionGatewayClient;

    public SupervisionPedidoController(SupervisionGatewayClient supervisionGatewayClient) {
        this.supervisionGatewayClient = supervisionGatewayClient;
    }

    @GetMapping
    public String verSupervision(
            @RequestParam(name = "estado", required = false, defaultValue = "") String estado,
            Model model,
            HttpServletResponse response) {
        String estadoNormalizado = estado.trim().toUpperCase();
        if (!estadoNormalizado.isEmpty()
                && !"PENDIENTE".equals(estadoNormalizado)
                && !"REVISADO".equals(estadoNormalizado)) {
            response.setStatus(HttpStatus.BAD_REQUEST.value());
            model.addAttribute("estado", estado);
            model.addAttribute("error", "El filtro de estado debe ser PENDIENTE, REVISADO o vacío.");
            model.addAttribute("revisiones", java.util.List.of());
            try {
                model.addAttribute("estadisticas", supervisionGatewayClient.obtenerEstadisticas());
            } catch (SupervisionApiException ignored) {
                model.addAttribute("estadisticas", null);
            }
            return "supervision-pedidos";
        }

        try {
            model.addAttribute("estado", estadoNormalizado);
            model.addAttribute("estadisticas", supervisionGatewayClient.obtenerEstadisticas());
            model.addAttribute("revisiones", supervisionGatewayClient.listarRevisiones(estadoNormalizado));
            return "supervision-pedidos";
        } catch (SupervisionApiException ex) {
            response.setStatus(ex.getStatusCode());
            model.addAttribute("error", ex.getMessage());
            return "error";
        }
    }

    @PostMapping("/{id}/revisar")
    public String revisarPedido(
            @PathVariable("id") Long id,
            @RequestParam(name = "observacion", required = false, defaultValue = "") String observacion,
            @RequestParam(name = "estado", required = false, defaultValue = "") String estado,
            RedirectAttributes redirectAttributes,
            Model model,
            HttpServletResponse response) {
        if (id == null || id <= 0) {
            response.setStatus(HttpStatus.BAD_REQUEST.value());
            model.addAttribute("error", "El identificador del pedido no es válido.");
            return "error";
        }

        if (observacion.isBlank()) {
            redirectAttributes.addFlashAttribute("error", "Debe ingresar una observación antes de registrar la revisión.");
            if (estado != null && !estado.isBlank()) {
                redirectAttributes.addAttribute("estado", estado.trim().toUpperCase());
            }
            return "redirect:/supervision/pedidos";
        }

        try {
            supervisionGatewayClient.registrarRevision(id, observacion.trim());
            redirectAttributes.addFlashAttribute("exito",
                    "Revisión registrada correctamente para el pedido #" + id + ".");
            if (estado != null && !estado.isBlank()) {
                redirectAttributes.addAttribute("estado", estado.trim().toUpperCase());
            }
            return "redirect:/supervision/pedidos";
        } catch (SupervisionApiException ex) {
            if (ex.getStatusCode() == 400 || ex.getStatusCode() == 404 || ex.getStatusCode() == 409) {
                redirectAttributes.addFlashAttribute("error", ex.getMessage());
                if (estado != null && !estado.isBlank()) {
                    redirectAttributes.addAttribute("estado", estado.trim().toUpperCase());
                }
                return "redirect:/supervision/pedidos";
            }
            response.setStatus(HttpStatus.SERVICE_UNAVAILABLE.value());
            model.addAttribute("error", ex.getMessage());
            return "error";
        }
    }
}

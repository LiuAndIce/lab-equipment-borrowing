package cn.group15.labborrow.controller;

import cn.group15.labborrow.dto.EquipmentRequest;
import cn.group15.labborrow.entity.Equipment;
import cn.group15.labborrow.entity.User;
import cn.group15.labborrow.exception.BusinessException;
import cn.group15.labborrow.service.EquipmentService;
import cn.group15.labborrow.vo.ApiResponse;
import jakarta.validation.Valid;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/equipments")
public class EquipmentController {
    private final EquipmentService equipmentService;

    public EquipmentController(EquipmentService equipmentService) { this.equipmentService = equipmentService; }

    @GetMapping
    public ApiResponse<List<Equipment>> list(@RequestParam(name = "keyword", required = false) String keyword,
                                             @RequestParam(name = "roomId", required = false) Long roomId,
                                             @RequestParam(name = "status", required = false) String status) {
        return ApiResponse.ok(equipmentService.list(keyword, roomId, status));
    }

    @GetMapping("/{id}")
    public ApiResponse<Equipment> detail(@PathVariable("id") Long id) { return ApiResponse.ok(equipmentService.detail(id)); }

    @PostMapping
    public ApiResponse<Void> create(@Valid @RequestBody EquipmentRequest request, HttpServletRequest httpRequest) {
        requireAdmin(httpRequest);
        equipmentService.create(request);
        return ApiResponse.ok("设备创建成功", null);
    }

    @PutMapping("/{id}")
    public ApiResponse<Void> update(@PathVariable("id") Long id, @Valid @RequestBody EquipmentRequest request,
                                    HttpServletRequest httpRequest) {
        requireAdmin(httpRequest);
        equipmentService.update(id, request);
        return ApiResponse.ok("设备更新成功", null);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable("id") Long id, HttpServletRequest httpRequest) {
        requireAdmin(httpRequest);
        equipmentService.delete(id);
        return ApiResponse.ok("设备删除成功", null);
    }
    private void requireAdmin(HttpServletRequest request) {
        User currentUser = (User) request.getAttribute("currentUser");
        if (currentUser == null || !"ADMIN".equals(currentUser.getRole())) {
            throw new BusinessException("Only administrators can maintain equipment");
        }
    }
}

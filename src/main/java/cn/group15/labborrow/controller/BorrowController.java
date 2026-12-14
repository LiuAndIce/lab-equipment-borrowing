package cn.group15.labborrow.controller;

import cn.group15.labborrow.dto.BorrowRequest;
import cn.group15.labborrow.entity.BorrowRecord;
import cn.group15.labborrow.entity.User;
import cn.group15.labborrow.service.BorrowService;
import cn.group15.labborrow.vo.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/borrows")
public class BorrowController {
    private final BorrowService borrowService;

    public BorrowController(BorrowService borrowService) { this.borrowService = borrowService; }

    @GetMapping
    public ApiResponse<List<BorrowRecord>> list(@RequestParam(name = "status", required = false) String status,
                                                @RequestParam(name = "borrowerId", required = false) Long borrowerId,
                                                HttpServletRequest request) {
        User currentUser = (User) request.getAttribute("currentUser");
        if (!"ADMIN".equals(currentUser.getRole())) borrowerId = currentUser.getId();
        return ApiResponse.ok(borrowService.list(status, borrowerId));
    }

    @PostMapping
    public ApiResponse<Void> borrow(@Valid @RequestBody BorrowRequest borrowRequest, HttpServletRequest request) {
        User currentUser = (User) request.getAttribute("currentUser");
        borrowService.borrow(currentUser.getId(), borrowRequest);
        return ApiResponse.ok("借用申请成功", null);
    }

    @PostMapping("/{id}/return")
    public ApiResponse<Void> returnEquipment(@PathVariable("id") Long id, HttpServletRequest request) {
        User currentUser = (User) request.getAttribute("currentUser");
        borrowService.returnEquipment(id, currentUser.getId());
        return ApiResponse.ok("设备归还成功", null);
    }
}

package ra.ss12.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ra.ss12.model.dto.AmountRequest;
import ra.ss12.model.dto.SupplyRequest;
import ra.ss12.model.entity.Supply;
import ra.ss12.model.response.ApiResponse;
import ra.ss12.service.SupplyService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/supplies")
@RequiredArgsConstructor
@Slf4j
public class SupplyController {
    private final SupplyService supplyService;

    // 1. Thêm vật tư
    @PostMapping
    public ResponseEntity<ApiResponse<Supply>> create(@RequestBody SupplyRequest request) {

        Supply supply = supplyService.create(request);

        log.info("Đã tạo mới vật tư: {} với ID: {}", supply.getName(), supply.getId());

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(201,"Created", supply));
    }

    // 4. Danh sách vật tư
    @GetMapping
    public ApiResponse<List<Supply>> getAll(){

        List<Supply> list = supplyService.getAll();

        log.debug("Số lượng vật tư: {}", list.size());

        return new ApiResponse<>(200,"Success",list);
    }

    // 5. Search
    @GetMapping("/search")
    public ApiResponse<List<Supply>> search(@RequestParam String name){

        List<Supply> list = supplyService.search(name);

        if(list.isEmpty()){
            log.info("Không tìm thấy vật tư nào khớp với từ khóa: {}",name);
        }

        return new ApiResponse<>(200,"Success",list);
    }

    // 6. Export
    @PatchMapping("/{id}/export")
    public ApiResponse<?> export(@PathVariable Long id,
                                 @RequestBody AmountRequest request){

        supplyService.export(id,request.getAmount());

        return new ApiResponse<>(200,"Export success",null);
    }

    // 7. Import
    @PatchMapping("/{id}/import")
    public ApiResponse<?> importSupply(@PathVariable Long id,
                                       @RequestBody AmountRequest request){

        supplyService.importSupply(id,request.getAmount());

        return new ApiResponse<>(200,"Import success",null);
    }
}

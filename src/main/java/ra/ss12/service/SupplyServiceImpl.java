package ra.ss12.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ra.ss12.model.dto.SupplyRequest;
import ra.ss12.model.entity.Supply;
import ra.ss12.model.entity.Transaction;
import ra.ss12.repository.SupplyRepository;
import ra.ss12.repository.TransactionRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public interface SupplyServiceImpl implements SupplyService{
    private final SupplyRepository supplyRepo;
    private final TransactionRepository transactionRepo;

    @Override
    public Supply create(SupplyRequest request) {

        if(request.getName()==null || request.getName().isBlank()){
            throw new RuntimeException("Tên vật tư không được trống");
        }

        Supply supply = Supply.builder()
                .name(request.getName())
                .provider(request.getProvider())
                .specification(request.getSpecification())
                .quantity(0)
                .isDeleted(false)
                .build();

        return supplyRepo.save(supply);
    }

    @Override
    public Supply update(Long id, SupplyRequest request) {

        Supply supply = supplyRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy vật tư"));

        supply.setName(request.getName());
        supply.setProvider(request.getProvider());
        supply.setSpecification(request.getSpecification());

        return supplyRepo.save(supply);
    }

    @Override
    public void delete(Long id) {

        Supply supply = supplyRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tồn tại"));

        if(supply.getIsDeleted()){
            throw new RuntimeException("Đã bị xóa");
        }

        supply.setIsDeleted(true);

        supplyRepo.save(supply);
    }

    @Override
    public List<Supply> getAll() {

        List<Supply> list = supplyRepo.findByIsDeletedFalse();

        log.debug("Query supplies size {}", list.size());

        return list;
    }

    @Override
    public List<Supply> search(String name) {

        return supplyRepo.findByNameContainingIgnoreCaseAndIsDeletedFalse(name);
    }

    @Override
    public void export(Long id, Integer amount) {

        Supply supply = supplyRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tồn tại"));

        if(supply.getQuantity() < amount){

            log.error("Thất bại khi xuất kho ID {}: yêu cầu {}, tồn {}", id, amount, supply.getQuantity());

            throw new RuntimeException("Số lượng tồn kho không đủ");
        }

        supply.setQuantity(supply.getQuantity() - amount);

        supplyRepo.save(supply);

        transactionRepo.save(Transaction.builder()
                .supplyId(id)
                .amount(amount)
                .type("EXPORT")
                .createdAt(LocalDateTime.now())
                .build());
    }

    @Override
    public void importSupply(Long id, Integer amount) {

        Supply supply = supplyRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tồn tại"));

        int old = supply.getQuantity();

        supply.setQuantity(old + amount);

        supplyRepo.save(supply);

        log.info("Nhập kho ID {}, số lượng +{}, tồn cũ {}",id,amount,old);

        transactionRepo.save(Transaction.builder()
                .supplyId(id)
                .amount(amount)
                .type("IMPORT")
                .createdAt(LocalDateTime.now())
                .build());
    }

    @Override
    public List<Map<String,Object>> dailyExport() {

        log.info("Bắt đầu thống kê daily export");

        LocalDateTime start = LocalDate.now().atStartOfDay();

        List<Object[]> data = transactionRepo.getDailyExport(start);

        List<Map<String,Object>> result = new ArrayList<>();

        for(Object[] row : data){

            Long id = (Long) row[0];
            Integer total = ((Number)row[1]).intValue();

            Supply s = supplyRepo.findById(id).orElse(null);

            Map<String,Object> map = new HashMap<>();
            map.put("supplyId", id);
            map.put("supplyName", s.getName());
            map.put("totalExport", total);

            result.add(map);
        }

        log.info("Hoàn thành thống kê daily export");

        return result;
    }

    @Override
    public Map<String,Object> topExport() {

        List<Object[]> list = transactionRepo.getTopExport();

        if(list.isEmpty()){
            throw new RuntimeException("Chưa có dữ liệu giao dịch để thống kê");
        }

        Object[] row = list.get(0);

        Long id = (Long) row[0];
        Integer total = ((Number)row[1]).intValue();

        Supply s = supplyRepo.findById(id).orElse(null);

        Map<String,Object> result = new HashMap<>();

        result.put("topSupplyName", s.getName());
        result.put("totalExportQuantity", total);

        return result;
    }
}

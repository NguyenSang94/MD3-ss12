package ra.ss12.service;

import ra.ss12.model.dto.SupplyRequest;
import ra.ss12.model.entity.Supply;

import java.util.List;
import java.util.Map;

public interface SupplyService {
    Supply create(SupplyRequest request);

    List<Supply> getAll();

    List<Supply> search(String name);

    void export(Long id, Integer amount);

    void importSupply(Long id, Integer amount);

    List<Map<String,Object>> dailyExport();

    Map<String,Object> topExport();
}


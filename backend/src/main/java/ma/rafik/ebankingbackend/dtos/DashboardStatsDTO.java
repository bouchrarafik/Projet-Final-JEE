package ma.rafik.ebankingbackend.dtos;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class DashboardStatsDTO {
    private long totalCustomers;
    private long totalAccounts;
    private long totalOperations;
    private double totalBalance;
    private long totalCurrentAccounts;
    private long totalSavingAccounts;
    private Map<String, Double> balanceByAccountType;
    private List<Map<String, Object>> recentOperations;
    private Map<String, Long> operationsByType;
}

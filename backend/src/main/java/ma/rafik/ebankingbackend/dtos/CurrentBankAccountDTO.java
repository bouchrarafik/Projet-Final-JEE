package ma.rafik.ebankingbackend.dtos;

import lombok.Data;
import lombok.EqualsAndHashCode;
import ma.rafik.ebankingbackend.enums.AccountStatus;

import java.util.Date;

@Data
@EqualsAndHashCode(callSuper = true)
public class CurrentBankAccountDTO extends BankAccountDTO {
    private double overDraft;
}

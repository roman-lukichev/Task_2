package model.request;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder(toBuilder = true)
public class OrderRequest {
    private List<String> ingredients;
}

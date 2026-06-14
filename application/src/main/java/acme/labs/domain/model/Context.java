package acme.labs.domain.model;


import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Getter
@Setter
@SuperBuilder
public class Context {
    private String pageId;
    private Long position;
    private String source;
    private String referrer;
    private String searchQuery;
}

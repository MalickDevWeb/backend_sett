package malick.devweb.sett_back.dto.reponses;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ReponseNominatim {

    @JsonProperty("place_id")
    private Long placeId;

    @JsonProperty("osm_id")
    private Long osmId;

    @JsonProperty("osm_type")
    private String osmType;

    private String licence;

    private Double lat;

    private Double lon;

    @JsonProperty("class")
    private String category;

    private String type;

    @JsonProperty("place_rank")
    private Integer placeRank;

    private Double importance;

    @JsonProperty("addresstype")
    private String addressType;

    private String name;

    @JsonProperty("display_name")
    private String displayName;

    private Address address;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Address {
        private String house_number;
        private String road;
        private String suburb;
        private String neighbourhood;
        private String city;
        private String town;
        private String village;
        private String municipality;
        private String county;
        private String state;
        private String region;
        private String country;
        private String country_code;
        private String postcode;
    }
}

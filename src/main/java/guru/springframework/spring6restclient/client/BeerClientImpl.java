package guru.springframework.spring6restclient.client;


import guru.springframework.spring6restclient.model.BeerDTO;
import guru.springframework.spring6restclient.model.BeerDTOPageImpl;
import guru.springframework.spring6restclient.model.BeerStyle;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.UUID;

/**
 * Created by jt, Spring Framework Guru.
 */
@Service
@RequiredArgsConstructor
public class BeerClientImpl implements BeerClient {

    public static final String GET_BEER_PATH = "/api/v1/beer";
    public static final String GET_BEER_BY_ID_PATH = "/api/v1/beer/{beerId}";

    private final RestClient.Builder restClientBuilder;

    @Override
    public Page<BeerDTO> listBeers() {
        return listBeers(null, null, null, null, null);
    }

    @Override
    public Page<BeerDTO> listBeers(String beerName, BeerStyle beerStyle, Boolean showInventory, Integer pageNumber, Integer pageSize) {
        RestClient client = restClientBuilder.build();

        UriComponentsBuilder uri = UriComponentsBuilder.fromPath(GET_BEER_PATH);
        if (StringUtils.hasText(beerName)) {
            uri.queryParam("beerName", beerName);
        }
        if (beerStyle != null) {
            uri.queryParam("beerStyle", beerStyle);
        }
        if (beerStyle != null) {
            uri.queryParam("beerStyle", beerStyle);
        }
        if (showInventory != null) {
            uri.queryParam("showInventory", showInventory);
        }
        if (pageNumber != null) {
            uri.queryParam("pageNumber", pageNumber);
        }
        if (pageSize != null) {
            uri.queryParam("pageSize", pageSize);
        }

        return client.get()
                .uri(uri.build().toUri())
                .retrieve()
                .body(BeerDTOPageImpl.class);
    }

    @Override
    public BeerDTO getBeerById(UUID beerId) {
        RestClient client = restClientBuilder.build();

        return client.get()
                .uri(uri -> uri.path(GET_BEER_BY_ID_PATH).build(beerId))
                .retrieve()
                .body(BeerDTO.class);
    }

    @Override
    public BeerDTO createBeer(BeerDTO newDto) {
        RestClient client = restClientBuilder.build();

        URI location = client.post()
                .uri(uri -> uri.path(GET_BEER_PATH).build())
                .body(newDto)
                .retrieve()
                .toBodilessEntity()
                .getHeaders()
                .getLocation();

        return client.get().uri(location)
                .retrieve()
                .body(BeerDTO.class);
    }

    @Override
    public BeerDTO updateBeer(BeerDTO beerDto) {
        RestClient client = restClientBuilder.build();

        client.put()
                .uri(uri -> uri.path(GET_BEER_BY_ID_PATH).build(beerDto.getId()))
                .body(beerDto)
                .retrieve()
                .toBodilessEntity();

        return getBeerById(beerDto.getId());
    }

    @Override
    public void deleteBeer(UUID beerId) {
        RestClient client = restClientBuilder.build();

        client.delete()
                .uri(uri -> uri.path(GET_BEER_BY_ID_PATH).build(beerId))
                .retrieve()
                .toBodilessEntity();
    }
}

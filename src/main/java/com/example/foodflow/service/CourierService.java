package com.example.foodflow.service;

import com.example.foodflow.entity.Delivery;
import com.example.foodflow.entity.Order;
import com.example.foodflow.entity.Restaurant;
import com.example.foodflow.entity.enums.DeliveryStatus;
import com.example.foodflow.repository.DeliveryRepository;
import com.example.foodflow.repository.RestaurantRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.geo.*;
import org.springframework.data.redis.connection.RedisGeoCommands;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Slf4j
public class CourierService {

    private final RedisTemplate<String, String> redisTemplate;
    private final DeliveryRepository deliveryRepository;
    private final RestaurantRepository restaurantRepository;
    private final SimpMessagingTemplate messagingTemplate;

    private static final String COURIER_GEO_KEY = "courier_locations";


    public void assignCourierToOrder(Order order) {
        Restaurant restaurant = restaurantRepository.findById(order.getRestaurantId())
                .orElseThrow(() -> new RuntimeException("რესტორანი ვერ მოიძებნა ID-ით: " + order.getRestaurantId()));

        Point searchPoint = new Point(restaurant.getLon(), restaurant.getLat());
        Distance searchDistance = new Distance(3.0, RedisGeoCommands.DistanceUnit.KILOMETERS);
        Circle area = new Circle(searchPoint, searchDistance);

        RedisGeoCommands.GeoRadiusCommandArgs args = RedisGeoCommands.GeoRadiusCommandArgs.newGeoRadiusArgs()
                .includeCoordinates()
                .includeDistance()
                .sortAscending();

        GeoResults<RedisGeoCommands.GeoLocation<String>> results =
                redisTemplate.opsForGeo().radius(COURIER_GEO_KEY, area, args);

        if (results != null && !results.getContent().isEmpty()) {
            GeoResult<RedisGeoCommands.GeoLocation<String>> nearest = results.getContent().get(0);
            String courierId = nearest.getContent().getName();

            log.info("კურიერი (ID: {}) დაინიშნა შეკვეთაზე (ID: {})", courierId, order.getId());

            Delivery delivery = new Delivery();
            delivery.setOrderId(order.getId());
            delivery.setCourierId(courierId);
            delivery.setStatus(DeliveryStatus.COURIER_ASSIGNED);
            delivery.setAssignedAt(Instant.now());
            deliveryRepository.save(delivery);

            messagingTemplate.convertAndSend("/queue/courier/" + courierId + "/assignments",
                    "ახალი შეკვეთაა ასაღები: " + order.getId());
        } else {
            log.warn("თავისუფალი კურიერი 3კმ რადიუსში ვერ მოიძებნა შეკვეთისთვის: {}", order.getId());
        }
    }

    public void courierGoOnline(String courierId, double lat, double lon) {
        redisTemplate.opsForGeo().add(COURIER_GEO_KEY, new Point(lon, lat), courierId);
        redisTemplate.expire(COURIER_GEO_KEY, 1, TimeUnit.HOURS);
        log.info("კურიერი {} ახლა აქტიურია.", courierId);
    }

    public void updateCourierLocation(String courierId, Long orderId, double lat, double lon) {
        redisTemplate.opsForGeo().add(COURIER_GEO_KEY, new Point(lon, lat), courierId);

        String topic = "/topic/orders/" + orderId + "/tracking";
        String locationJson = String.format("{\"lat\": %f, \"lon\": %f}", lat, lon);

        messagingTemplate.convertAndSend(topic, locationJson);
        log.debug("Tracking update for Order {}: [{}, {}]", orderId, lat, lon);
    }
}
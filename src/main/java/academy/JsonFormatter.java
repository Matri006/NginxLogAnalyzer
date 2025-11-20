package academy;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.lang.reflect.Array;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

public class JsonFormatter implements Formatter{

    @Override
    public String format(Statistic statistic){
        List<String> files = statistic.files();
        Long totalRequestCount = statistic.totalRequestCount();
        ResponseSizeStats responseSizeInBytes = statistic.responseSizeInBytes();
        Map<String, Long> resources = statistic.resources();
        Map<Integer, Long> responseCodes = statistic.responseCodes();
        List<RequestPerDate> requestPerDate = statistic.requestPerDate();
        List<String> protocols = statistic.protocols();
        LocalDate from = statistic.from();
        LocalDate to = statistic.to();
        ObjectMapper mapper = new ObjectMapper();
        mapper.enable(SerializationFeature.INDENT_OUTPUT);
        ObjectNode report = mapper.createObjectNode();
        ArrayNode jsonFiles = mapper.createArrayNode();
        for(String file: files){
            jsonFiles.add(file);
        }
        report.set("files",jsonFiles);
        report.put("totalRequestsCount", totalRequestCount);
        ObjectNode responseSizeInBytesJson = mapper.createObjectNode();
        responseSizeInBytesJson.put("average", responseSizeInBytes.average());
        responseSizeInBytesJson.put("max", responseSizeInBytes.max());
        responseSizeInBytesJson.put("p95", responseSizeInBytes.p95());
        report.set("responseSizeInBytes",responseSizeInBytesJson);
        ArrayNode resourcesJson = mapper.createArrayNode();
        for(Map.Entry<String, Long> entry: resources.entrySet()){
            ObjectNode obj = mapper.createObjectNode();
            obj.put("resource", entry.getKey());
            obj.put("totalRequestsCount", entry.getValue());
            resourcesJson.add(obj);
        }
        report.set("resources", resourcesJson);
        ArrayNode responseCodesJson = mapper.createArrayNode();
        for(Map.Entry<Integer, Long> entry: responseCodes.entrySet()){
            ObjectNode el = mapper.createObjectNode();
            el.put("code", entry.getKey());
            el.put("totalResponsesCount", entry.getValue());
            responseCodesJson.add(el);
        }
        report.set("responseCodes", responseCodesJson);
        ArrayNode requestsPerDateJson = mapper.createArrayNode();
        for(RequestPerDate request: requestPerDate){
            ObjectNode obj = mapper.createObjectNode();
            obj.put("date", request.date());
            obj.put("weekday", request.weekday());
            obj.put("totalRequestsCount", request.totalRequestsCount());
            obj.put("totalRequestsPercentage", request.totalRequestsPercentage());
            requestsPerDateJson.add(obj);
        }
        report.set("requestsPerDate", requestsPerDateJson);
        ArrayNode uniqueProtocolsJson = mapper.createArrayNode();
        for(String protocol: protocols){
            uniqueProtocolsJson.add(protocol);
        }
        report.set("uniqueProtocols", uniqueProtocolsJson);
        try {
            return mapper.writeValueAsString(report);
        } catch (JsonProcessingException e){
            throw new RuntimeException("Ошибка маппинга Json: " + e.getMessage());
        }
    }
}

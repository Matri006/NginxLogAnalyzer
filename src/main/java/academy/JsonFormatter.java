package academy;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.util.List;
import java.util.Map;

public class JsonFormatter implements Formatter {
    private final ObjectMapper mapper;

    public JsonFormatter() {
        this.mapper = new ObjectMapper();
        mapper.enable(SerializationFeature.INDENT_OUTPUT);
    }

    @Override
    public String format(Statistic statistic) {
        try {
            ObjectNode report = createReport(statistic);
            return mapper.writeValueAsString(report);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Ошибка маппинга Json: " + e.getMessage(), e);
        }
    }

    private ObjectNode createReport(Statistic statistic) {
        ObjectNode report = mapper.createObjectNode();

        report.set("files", createFilesArray(statistic.files()));
        report.put("totalRequestsCount", statistic.totalRequestCount());
        report.set("responseSizeInBytes", createResponseSizeNode(statistic.responseSizeInBytes()));
        report.set("resources", createResourcesArray(statistic.resources()));
        report.set("responseCodes", createResponseCodesArray(statistic.responseCodes()));
        report.set("requestsPerDate", createRequestsPerDateArray(statistic.requestPerDate()));
        report.set("uniqueProtocols", createProtocolsArray(statistic.protocols()));

        return report;
    }

    private ArrayNode createFilesArray(List<String> files) {
        ArrayNode array = mapper.createArrayNode();
        files.forEach(array::add);
        return array;
    }

    private ObjectNode createResponseSizeNode(ResponseSizeStats responseSize) {
        ObjectNode node = mapper.createObjectNode();
        node.put("average", responseSize.average());
        node.put("max", responseSize.max());
        node.put("p95", responseSize.p95());
        return node;
    }

    private ArrayNode createResourcesArray(Map<String, Long> resources) {
        ArrayNode array = mapper.createArrayNode();
        resources.forEach((resource, count) -> {
            ObjectNode node = mapper.createObjectNode();
            node.put("resource", resource);
            node.put("totalRequestsCount", count);
            array.add(node);
        });
        return array;
    }

    private ArrayNode createResponseCodesArray(Map<Integer, Long> responseCodes) {
        ArrayNode array = mapper.createArrayNode();
        responseCodes.forEach((code, count) -> {
            ObjectNode node = mapper.createObjectNode();
            node.put("code", code);
            node.put("totalResponsesCount", count);
            array.add(node);
        });
        return array;
    }

    private ArrayNode createRequestsPerDateArray(List<RequestPerDate> requestsPerDate) {
        ArrayNode array = mapper.createArrayNode();
        requestsPerDate.forEach(request -> {
            ObjectNode node = mapper.createObjectNode();
            node.put("date", request.date());
            node.put("weekday", request.weekday());
            node.put("totalRequestsCount", request.totalRequestsCount());
            node.put("totalRequestsPercentage", request.totalRequestsPercentage());
            array.add(node);
        });
        return array;
    }

    private ArrayNode createProtocolsArray(List<String> protocols) {
        ArrayNode array = mapper.createArrayNode();
        protocols.forEach(array::add);
        return array;
    }
}

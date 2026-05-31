package com.github.ivanbakurevich.progressive.core.swagger.aggregator.util.constants;

import lombok.experimental.UtilityClass;

@UtilityClass
public class Metrics {



    public static final class Names {
        public static final String FETCH_TOTAL = "openapi.fetch.total";
        public static final String FETCH_FLOW_TOTAL = "openapi.fetch.flow.total";
        public static final String FETCH_FALLBACK_CAUSE_TOTAL = "openapi.fetch.fallback.cause.total";

        public static final String REGISTRY_SERVICES_COUNT = "registry.services.count";

    }

    public static final class Tags {
        public static final String SERVICE_ID = "serviceId";
        public static final String OUTCOME = "outcome";
        public static final String REASON = "reason";
        public static final String CAUSE = "cause";
        public static final String FLOW = "flow";
        public static final String SOURCE = "source";
    }

    public static final class Flows {
        public static final String FLOW_NETWORK_304 = "network_304";
        public static final String FLOW_NETWORK_FULL = "network_200";
        public static final String FLOW_FALLBACK = "fallback_recovered";
        public static final String FLOW_FATAL = "fatal_error";
    }


    public static final class Outcomes {
        public static final String SUCCESS = "success";
        public static final String FAILURE = "failure";
    }

    public static final class Reasons {
        public static final String NONE = "none";
        //todo добавить маппинги исключений на константы причин в determineReason()
        public static final String NETWORK_ERROR = "network_error";
        public static final String NO_INSTANCES = "no_instances";
        public static final String TIMEOUT = "timeout";
    }

    public static final class Sources {
        public static final String DISCOVERY = "discovery";
        public static final String CACHE_ONLY = "cache_only";
    }

}

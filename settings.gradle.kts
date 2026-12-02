rootProject.name = "rag-example"

include("server:app")
include("server:services:conversation-service")
include("server:services:file-service")
include("server:services:chat-service")
include("server:services:rabbitmq")
include("server:services:rag-analytics")
include("server:services:kafka:config")
include("server:services:kafka:consumer")
include("server:services:kafka:producer")
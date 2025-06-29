package org.igniterealtime.openfire.botz;

//import lombok.extern.flogger.Flogger;
import org.apache.commons.lang3.StringUtils;
import org.igniterealtime.openfire.botz.BotzConnection;
import org.igniterealtime.openfire.botz.BotzPacketReceiver;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.dom4j.Element;
import org.xmpp.packet.JID;
import org.xmpp.packet.Packet;
import org.xmpp.packet.IQ;
//
//import java.io.IOException;
//import java.net.URISyntaxException;
//import java.util.LinkedList;
//import java.util.List;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
//import java.util.concurrent.atomic.AtomicBoolean;
//import java.util.stream.Collectors;
//import static java.lang.Thread.sleep;

public class ChatBotPacketReceiver implements BotzPacketReceiver {
// see https://github.com/igniterealtime/Botz

    private static final Logger Log = LoggerFactory.getLogger(ChatBotPacketReceiver.class);
    private final ChatBot plugin;
//    private ExecutorService executor;
    private BotzConnection bot;
    //    private Options options;
    private String prompt;

    public ChatBotPacketReceiver(ChatBot plugin) {
        this.plugin = plugin;
    }

    @Override
    public void initialize(BotzConnection botzConnection) {
        this.bot = botzConnection;
    }

    @Override
    public void processIncoming(Packet packet) {
        if (plugin.isEnabled() && plugin.getBotzJid().equals(packet.getTo())) {
            // Messages
            if (packet instanceof org.xmpp.packet.Message && !StringUtils.isEmpty(((org.xmpp.packet.Message) packet).getBody())) {
                org.xmpp.packet.Message.Type type = ((org.xmpp.packet.Message) packet).getType();
                switch (type) {
                    case chat:
                        Log.info("One-to-one chat or private message received");
                        Log.info("Received message:"+packet.toXML());
                        // Private message or one-on-one message received, use ChatLanguageModel
                        forward((org.xmpp.packet.Message) packet);
                        break;
                    case groupchat:
                        Log.info("Groupchat message received");
                        Log.info("Received message:"+packet.toXML());

                        if (plugin.isGroupchatEnabled()){
                            forward((org.xmpp.packet.Message) packet);
                        }
//                        JID from = packet.getFrom();
//                        if (!plugin.alias.equals(from.getResource())) {
//                            converse((org.xmpp.packet.Message) packet);
//                        }
                        break;
                    case normal:
                        Log.info("Normal message received");
                        // Don't forward to AI ChatModel because there is no back channel
                        // respond((org.xmpp.packet.Message) packet);
                        break;
                    case headline:
                        Log.info("Headline message received");
                        break;
                    case error:
                        break;
                }
            }
            // IQs 
            if (packet instanceof org.xmpp.packet.IQ) {
                Log.info("IQ received");
                org.xmpp.packet.IQ.Type type = ((org.xmpp.packet.IQ) packet).getType();
                Element childElement = ((org.xmpp.packet.IQ) packet).getChildElement();
                switch (type) {
                    case get:
                        // is this XMPP Ping?
                        String namespace = null;
                        String ELEMENT_NAME = "ping";
                        String NAMESPACE_XMPP_PING = "urn:xmpp:ping";
                        Log.info("IQ Get received");

                        if (childElement != null) {
                            namespace = childElement.getNamespaceURI();
                        }
                        if (namespace == null) {
                            Log.debug("Invalid XMPP");
                            // this isn't valid XMPP.
                            // final IQ response = IQ.createResultIQ(iq);
                            // response.setError(Condition.bad_request);
                        }
                        if (Objects.equals(namespace, NAMESPACE_XMPP_PING)) {
                            // Send Pong to inform that Botz is alive
                            Log.info("XMPP Ping received");
                            final IQ response;
                            response = IQ.createResultIQ((org.xmpp.packet.IQ) packet);
                            bot.sendPacket((org.xmpp.packet.IQ) response);
                        }
                        break;
                    case set:
                        break;
                    case result:
                        break;
                    case error:
                        break;
                }
            }
        }
    }

    private void converse(org.xmpp.packet.Message message) {
        Log.info("converse: {}", message);

//        executor.execute(new Runnable() {
//            @Override
//            public void run() {
//                OllamaAPI ollamaAPI = plugin.getChatModelSettings().getUrl().startsWith("http") ? new OllamaAPI(plugin.getChatModelSettings().getUrl()) : new OllamaAPI("http://"+plugin.getChatModelSettings().getUrl());
//                ollamaAPI.setVerbose(true);
//                StringBuilder sb = new StringBuilder();
//                AtomicBoolean completed = new AtomicBoolean(false);
//                OllamaStreamHandler streamHandler = (s) -> {
//                    if(s.length() <= sb.length()) {
//                        completed.set(true);
//                        Log.info("OllamaStreamHandler.Result: {}", sb.toString());
//                    } else {
//                        Log.info("OllamaStreamHandler.fragment: {}", s);
//                        plugin.sendChatState(message.getFrom(), ChatState.composing);
//                        String msg = s.substring(sb.length() , s.length());
//                        sb.append(msg);
//
//                    }
//                };
//
//                List<OllamaChatMessage> messages = plugin.getCachedMessages(message.getFrom().asBareJID()).stream().map(msg -> new OllamaChatMessage(msg.getRole(), msg.getContent())).collect(Collectors.toList());
//                OllamaChatRequest request = OllamaChatRequestBuilder.getInstance(plugin.getChatModelSettings().getModel())
//                        .withMessages(messages)
//                        .withMessage(OllamaChatMessageRole.USER, message.getBody())
//                        .withOptions(options)
//                        .withStreaming()
//                        .build();
//                OllamaChatResult result = null;
//                try {
//                    try {
//                        for (int count = 0; !ollamaAPI.ping() && count < 10; count++) {
//                            try {
//                                sleep(100);
//                            } catch (InterruptedException e) {
//                                Log.info("Interrupted while pinging ollama API", e);
//                            }
//                        }
//                    }catch(Exception  e) {
//                        Log.info("Problem encountered pinging ollama API", e);
//                    }
//
//                    try {
//                        result = ollamaAPI.chat(request, streamHandler);
//                        while (!completed.get()) {
//                           sleep(100);
//                        }
//                    } catch (ToolInvocationException e) {
//                        Log.info("Problem encountered invocing ollamaAPI.chat()", e);
//                    }
//                } catch (OllamaBaseException | IOException | InterruptedException e) {
//                  Log.info(String.format("Problem encountered performing request: %s", request),e);
//                }
//                Log.info("Converse.Result: {}", sb.toString());
//
//                if (result != null && result.getHttpStatusCode() == 200  && !StringUtils.isEmpty(result.getResponse())) {
//                    LinkedList<Message> updated = result.getChatHistory().stream().map(message -> new Message(message)).collect(Collectors.toCollection(LinkedList::new));
//                    plugin.updateCache(message.getFrom(), updated);
//
//                    org.xmpp.packet.Message newMessage = new org.xmpp.packet.Message();
//                    newMessage.setType(org.xmpp.packet.Message.Type.groupchat);
//                    newMessage.setTo(message.getFrom().asBareJID());
//                    if(!StringUtils.isEmpty(message.getThread())){
//                        newMessage.setThread(message.getThread());
//                    }
//                    newMessage.setBody(result.getResponse());
//                    bot.sendPacket(newMessage);
//
//                } else {
//                    LinkedList<Message> updated = messages.stream().map(message -> new Message(message)).collect(Collectors.toCollection(LinkedList::new));
//                    updated.add(new Message(OllamaChatMessageRole.USER, message.getBody()));
//                    String answer = sb.length() > 0 ? sb.toString() : NO_ANSWER;
//                    updated.add(new Message(OllamaChatMessageRole.ASSISTANT, answer));
//                    plugin.updateCache(message.getFrom(), updated);
//                    org.xmpp.packet.Message newMessage = new org.xmpp.packet.Message();
//                    newMessage.setType(org.xmpp.packet.Message.Type.groupchat);
//                    newMessage.setTo(message.getFrom().asBareJID());
//                    if(!StringUtils.isEmpty(message.getThread())){
//                        newMessage.setThread(message.getThread());
//                    }
//                    newMessage.setBody(answer);
//                    bot.sendPacket(newMessage);
//                }
//            }
//        });
    }

    private void respond(org.xmpp.packet.Message message) {
//        executor.execute(new Runnable() {
//            @Override
//            public void run() {
//                OllamaAPI ollamaAPI = plugin.getChatModelSettings().getUrl().startsWith("http") ? new OllamaAPI(plugin.getChatModelSettings().getUrl()) : new OllamaAPI("http://"+plugin.getChatModelSettings().getUrl());
//                ollamaAPI.setVerbose(true);
//                StringBuilder sb = new StringBuilder();
//                AtomicBoolean completed = new AtomicBoolean(false);
//                OllamaStreamHandler streamHandler = (s) -> {
//                    if(s.length() <= sb.length()) {
//                        completed.set(true);
//                        Log.info("OllamaStreamHandler.Result: {}", sb.toString());
//                    } else {
//                        Log.info("OllamaStreamHandler.fragment: {}", s);
//                        plugin.sendChatState(message.getFrom(), ChatState.composing);
//                        String msg = s.substring(sb.length(), s.length());
//                        sb.append(msg);
//                    }
//                };
//
//                List<OllamaChatMessage> messages = new LinkedList<>();
//
//
//                OllamaChatRequest request = (!StringUtils.isEmpty(plugin.getChatModelSettings().getSystemPrompt()) ?
//                        OllamaChatRequestBuilder.getInstance(plugin.getChatModelSettings().getModel()).withMessage(OllamaChatMessageRole.SYSTEM, prompt)
//                        : OllamaChatRequestBuilder.getInstance(plugin.getChatModelSettings().getModel()))
//                        .withMessage(OllamaChatMessageRole.USER, message.getBody())
//                        .withOptions(options)
//                        .withStreaming()
//                        .build();
//                OllamaChatResult result = null;
//                try {
//                    try {
//                        for (int count = 0; !ollamaAPI.ping() && count < 10; count++) {
//                            try {
//                                sleep(100);
//                            } catch (InterruptedException e) {
//                                Log.debug("Interrupted while pinging ollama API", e);
//                            }
//                        }
//                    }catch(Exception  e) {
//                        Log.debug("Problem encountered pinging ollama API", e);
//                    }
//
//                    try {
//                        result = ollamaAPI.chat(request, streamHandler);
//                        while (!completed.get()) {
//                                sleep(100);
//                        }
//                    } catch (ToolInvocationException e) {
//                        Log.info("Problem encountered invocing ollamaAPI.chat()", e);
//                    }
//
//                } catch (OllamaBaseException | IOException | InterruptedException e) {
//                    Log.info(String.format("Problem encountered performing request: %s", request),e);
//                }
//
//                if (result != null && result.getHttpStatusCode() == 200  && !StringUtils.isEmpty(result.getResponse())) {
//                    org.xmpp.packet.Message newMessage = new org.xmpp.packet.Message();
//                    newMessage.setType(org.xmpp.packet.Message.Type.normal);
//                    newMessage.setTo(message.getFrom());
//                    if(!StringUtils.isEmpty(message.getThread())){
//                        newMessage.setThread(message.getThread());
//                    }
//                    newMessage.setBody(result.getResponse());
//                    bot.sendPacket(newMessage);
//                } else {
//                    String answer = sb.length() > 0 ? sb.toString() : NO_ANSWER;
//                    org.xmpp.packet.Message newMessage = new org.xmpp.packet.Message();
//                    newMessage.setType(org.xmpp.packet.Message.Type.normal);
//                    newMessage.setTo(message.getFrom());
//                    if(!StringUtils.isEmpty(message.getThread())){
//                        newMessage.setThread(message.getThread());
//                    }
//
//                    // String agentAnswer = assistant.answer(userQuery);
//                    newMessage.setBody(answer);
//                    bot.sendPacket(newMessage);
//                }
//            }
//        });
    }

    private void forward(org.xmpp.packet.Message message) {
//        executor.execute(new Runnable() {
//            @Override
//            public void run() {
//                OllamaAPI ollamaAPI = plugin.getChatModelSettings().getUrl().startsWith("http") ? new OllamaAPI(plugin.getChatModelSettings().getUrl()) : new OllamaAPI("http://"+plugin.getChatModelSettings().getUrl());
//                ollamaAPI.setVerbose(true);
//                StringBuilder sb = new StringBuilder();
//                AtomicBoolean completed = new AtomicBoolean(false);
//                OllamaStreamHandler streamHandler = (s) -> {
//                    if(s.length() <= sb.length()) {
//                        completed.set(true);
//                        Log.info("OllamaStreamHandler.Result: {}", sb.toString());
//                    } else {
//                        Log.info("OllamaStreamHandler.fragment: {}", s);
                        plugin.sendChatState(message.getFrom(), ChatState.composing);

//                        String msg = s.substring(sb.length(), s.length());
//                        sb.append(msg);
//                    }
//                };
//
//                List<OllamaChatMessage> messages = new LinkedList<>();
//
                        Log.info("Message forwarding: {}", message.getBody());

//
//                OllamaChatRequest request = (!StringUtils.isEmpty(plugin.getChatModelSettings().getSystemPrompt()) ?
//                        OllamaChatRequestBuilder.getInstance(plugin.getChatModelSettings().getModel()).withMessage(OllamaChatMessageRole.SYSTEM, prompt)
//                        : OllamaChatRequestBuilder.getInstance(plugin.getChatModelSettings().getModel()))
//                        .withMessage(OllamaChatMessageRole.USER, message.getBody())
//                        .withOptions(options)
//                        .withStreaming()
//                        .build();
//                OllamaChatResult result = null;
//                try {
//                    try {
//                        for (int count = 0; !ollamaAPI.ping() && count < 10; count++) {
//                            try {
//                                sleep(100);
//                            } catch (InterruptedException e) {
//                                Log.debug("Interrupted while pinging ollama API", e);
//                            }
//                        }
//                    }catch(Exception  e) {
//                        Log.debug("Problem encountered pinging ollama API", e);
//                    }
//
//                    try {
//                        result = ollamaAPI.chat(request, streamHandler);
//                        while (!completed.get()) {
//                                sleep(100);
//                        }
//                    } catch (ToolInvocationException e) {
//                        Log.info("Problem encountered invocing ollamaAPI.chat()", e);
//                    }
//
//                } catch (OllamaBaseException | IOException | InterruptedException e) {
//                    Log.info(String.format("Problem encountered performing request: %s", request),e);
//                }
//
//                if (result != null && result.getHttpStatusCode() == 200  && !StringUtils.isEmpty(result.getResponse())) {
//                    org.xmpp.packet.Message newMessage = new org.xmpp.packet.Message();
//                    newMessage.setType(org.xmpp.packet.Message.Type.normal);
//                    newMessage.setTo(message.getFrom());
//                    if(!StringUtils.isEmpty(message.getThread())){
//                        newMessage.setThread(message.getThread());
//                    }
//                    newMessage.setBody(result.getResponse());
//                    bot.sendPacket(newMessage);
//                } else {
//                    String answer = sb.length() > 0 ? sb.toString() : NO_ANSWER;
//                    org.xmpp.packet.Message newMessage = new org.xmpp.packet.Message();
//                    newMessage.setType(org.xmpp.packet.Message.Type.normal);
//                    newMessage.setTo(message.getFrom());
//                    if(!StringUtils.isEmpty(message.getThread())){
//                        newMessage.setThread(message.getThread());
//                    }
//
//                    // String agentAnswer = assistant.answer(userQuery);
//                    newMessage.setBody(answer);
//                    bot.sendPacket(newMessage);
//                }

                // Prepare message to be forwarded

        org.xmpp.packet.Message newMessage = new org.xmpp.packet.Message();
        newMessage.setType(message.getType());
        newMessage.setFrom("assistant@localhost");
        newMessage.setTo("assistant.localhost");
        newMessage.setBody(message.getBody());
        newMessage.addChildElement("x", "http://jabber.org/protocol/muc#user");

        Log.info("Forwarding message:"+newMessage.toXML());

        bot.sendPacket(newMessage);
            }
//        });
//    }

    @Override
    public void processIncomingRaw(String s) {
        Log.trace(String.format("<EXEC>\n%s", s), new Exception());
    }

    @Override
    public void terminate() {
//        if (executor != null) {
//            try {
//                executor.shutdown();
//            } catch (Exception e) {
//                Log.debug("Unable to shutdown executor service", e);
//            } finally {
//                executor = null;
//            }
//        }
    }

}

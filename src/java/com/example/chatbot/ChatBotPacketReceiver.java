package com.example.chatbot;

import org.apache.commons.lang3.StringUtils;

import org.jivesoftware.openfire.XMPPServer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.dom4j.Element;
import org.xmpp.packet.*;

import java.util.Objects;

import static java.util.Objects.isNull;

public class ChatBotPacketReceiver implements BotzPacketReceiver {
// see https://github.com/igniterealtime/Botz

    private static final Logger Log = LoggerFactory.getLogger(ChatBotPacketReceiver.class);
    private final ChatBot plugin;
    private BotzConnection bot;

    public ChatBotPacketReceiver(ChatBot plugin) {
        this.plugin = plugin;
    }

    @Override
    public void initialize(BotzConnection botzConnection) {
        this.bot = botzConnection;
    }

    @Override
    public void processIncoming(Packet packet) {
        String muc = null;

        Log.info("Received message:"+packet.toXML());

//        if (plugin.isEnabled() && plugin.getBotJid()!=null && plugin.getBotJid().equals(packet.getTo())) {
        if (plugin.isEnabled() && plugin.getBotJid()!=null) {

            // Presence
            if (packet instanceof org.xmpp.packet.Presence) {
                org.xmpp.packet.Presence.Type type = ((org.xmpp.packet.Presence) packet).getType();
                if (type != null) {
                    switch (type) {
                        case error -> {
                            Log.info("Presence error received {}", packet.getID());
                        }
                        case unavailable -> {
                            Log.info("Presence unavailable received {}", packet.getID());
                        }
                        case subscribe -> {
                            Log.info("Presence subscribe received {}", packet.getID());
                        }
                        case subscribed -> {
                            Log.info("Presence subscribed received {}", packet.getID());
                        }
                        case unsubscribe -> {
                            Log.info("Presence unsubscribe received {}", packet.getID());
                        }
                        case unsubscribed -> {
                            Log.info("Presence unsubscribed received {}", packet.getID());
                        }
                        case probe -> {
                            Log.info("Presence probe received {}", packet.getID());
                        }
                    }
                }
            }
            else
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
                            bot.sendPacket(response);
                        }
                        break;
                    case set:
                    case result:
                    case error:
                        break;
                } // IQ type handler
            } // IQ handler
            else
            // Messages
            if (packet instanceof org.xmpp.packet.Message && !StringUtils.isEmpty(((org.xmpp.packet.Message) packet).getBody())) {
                org.xmpp.packet.Message.Type type = ((org.xmpp.packet.Message) packet).getType();
                switch (type) {
                    case chat:
                        Log.info("One-to-one chat or private message received {}", packet.getID());

                    // Private message or one-on-one message received, forward to LargeLanguageModel
                        if (!packet.getFrom().toString().equals(ChatBot.getComponentJid())) {
                            forward((org.xmpp.packet.Message) packet);
                            Log.info("One-to-one chat or private message forwarded:"+packet.toXML());
                        }
                        break;
                    case groupchat:
                        Log.info("Groupchat message received {}", packet.getID());

//                        String lastStanza = plugin.getLastStanzaId(); //UUID.randomUUID().toString(); import java.util.UUID;
                        // Groupchat message received, use ChatLanguageModel if groupchat is enabled
                        // TODO fix hardcoded chatroom address
                        //if (plugin.isGroupchatEnabled() && (!packet.getFrom().equals(new JID("chat@conference.localhost/Assistant")) && !packet.getFrom().equals(new JID("assistant.localhost")))) {
                        if (plugin.isGroupchatEnabled() && (packet.getID() != null) && !packet.getFrom().toString().equals(ChatBot.getComponentJid())) {
                            forward((org.xmpp.packet.Message) packet);
                            Log.info("Groupchat message forwarded:"+packet.toXML());
                        }
                        break;
                    case normal:
                        Log.info("Normal message received");
                        // Don't forward to AI ChatModel because there is no back channel for normal and headline messages
                        break;
                    case headline:
                        Log.info("Headline message received");
                        break;
                    case error:
                        break;
                }
            } // Message with body received
            else {
                Log.info("Packet (Message) received without body");
                // invite packet received?
                // auto accept MUC invitations

                Message message = (Message) packet;
                Element childElement = message.getChildElement("x", "http://jabber.org/protocol/muc#user");
                if (childElement != null) {
                    Log.info("Message Element:"+childElement.getName());

                    Element inviteElement = childElement.element("invite");

                    if (inviteElement != null) {
                        muc = packet.getFrom().toString();
                    }
                }
                else {
                    childElement = message.getChildElement("x", "jabber:x:conference");
                    if (childElement != null) {
                        muc = childElement.attribute("jid").getStringValue();
                    }
                }

                if (muc != null) {
                    Log.info("Auto-accept MUC invitation " + muc);

                    Presence presence = new Presence();
                    presence.setTo(muc + "/" + plugin.getNickName());
                    presence.setFrom(plugin.getBotJid());
                    presence.addChildElement("x", "http://jabber.org/protocol/muc");
                    XMPPServer.getInstance().getPresenceRouter().route(presence);
                    //bot.sendPacket(presence);
                }
            } // Message without body
        } // plugin is enabled && BotJid is initialized
    }

    private void forward(org.xmpp.packet.Message message) {

        plugin.sendChatState(message.getFrom(), ChatState.composing);
        Log.info("Message forwarding:"+message.toXML());

        // Prepare message according to XEP-0297: Stanza Forwarding
        // See https://xmpp.org/extensions/xep-0297.html

        org.xmpp.packet.Message newMessage = new org.xmpp.packet.Message();

        // Psi client doesn't include <x xmlns='http://jabber.org/protocol/muc#user' />
        // to indicate a 'chat' message is a Private Message

        // org.xmpp.packet.Message newMessage = message.createCopy();
        // newMessage.addChildElement("x", "http://jabber.org/protocol/muc#user");
        Forwarded forwarded = new Forwarded(message);
        newMessage.addExtension(forwarded);

        org.xmpp.packet.Message.Type type = (message).getType();
        //        newMessage.setType(message.getType());
        //        newMessage.setTo(message.getFrom());
        //        newMessage.setFrom(message.getFrom());

        switch (type) {
            case chat:
            case groupchat:
                Log.info("One-to-one chat or private or groupchat message to be forwarded");
                // TODO make user and domain address configurable
                newMessage.setTo(ChatBot.getComponentJid());
                newMessage.setFrom(new JID(bot.getUsername(), ChatBot.getDomain(), null)); // "assistant@localhost");
                newMessage.setBody(message.getBody());
                break;
            case normal:
            case headline:
                break;
        }

        bot.sendPacket(newMessage);
        Log.info("Forwarding message:"+newMessage.toXML());

    }

    @Override
    public void processIncomingRaw(String s) {
        Log.trace(String.format("<EXEC>\n%s", s), new Exception());
    }

    @Override
    public void terminate() {}

}

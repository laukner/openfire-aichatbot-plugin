package com.example.chatbot;

import lombok.Getter;
import org.apache.commons.lang3.StringUtils;
import org.dom4j.Element;
import org.jivesoftware.openfire.XMPPServer;
import org.jivesoftware.openfire.archive.ArchiveSearcher;
import org.jivesoftware.openfire.archive.ConversationManager;
import org.jivesoftware.openfire.archive.MonitoringConstants;
import org.jivesoftware.openfire.container.Plugin;
import org.jivesoftware.openfire.container.PluginClassLoader;
import org.jivesoftware.openfire.container.PluginManager;

import org.jivesoftware.openfire.muc.*;
import org.jivesoftware.openfire.muc.MUCOccupant;
import org.jivesoftware.openfire.muc.MUCEventDispatcher;
import org.jivesoftware.openfire.muc.MUCEventListener;
import org.jivesoftware.openfire.muc.MUCRoom;
import org.jivesoftware.openfire.muc.MultiUserChatManager;

import org.jivesoftware.openfire.plugin.MonitoringPlugin;
import org.jivesoftware.util.JiveGlobals;
import org.jivesoftware.util.PropertyEventDispatcher;
import org.jivesoftware.util.PropertyEventListener;
import org.jivesoftware.util.cache.Cache;
import org.jivesoftware.util.cache.CacheFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.xmpp.packet.*;

import java.io.File;
import java.util.LinkedList;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.locks.Lock;

import static java.lang.Thread.sleep;

public class ChatBot implements Plugin, PropertyEventListener, MUCEventListener {
    private static final Logger Log = LoggerFactory.getLogger(ChatBot.class);
    @Getter
    private static final String domain = XMPPServer.getInstance().getServerInfo().getXMPPDomain();

    @Getter
    private static String componentJid = Constants.COMPONENT_JID_DEFAULT; //"assistant"+"."+domain;

    private static final String hostname = XMPPServer.getInstance().getServerInfo().getHostname();
    private static MultiUserChatManager mucManager = XMPPServer.getInstance().getMultiUserChatManager();
    @Getter
    private final Cache<JID, LinkedList<Message>> cache = CacheFactory.createCache(Constants.CHATBOT_LLM_CACHE_NAME);

    private BotzConnection bot;
    private ConversationManager conversationManager;
    private ArchiveSearcher archiveSearcher;
    private static JID botJid = null;

    @Getter
    private String lastStanzaId;

    @Getter
    private boolean enabled = true;

    @Getter
    private boolean groupchatEnabled = true;

    @Getter
    String nickName = Constants.CHATBOT_ALIAS_DEFAULT;

    public JID getBotJid() {
        if (botJid == null) {
            try {
                botJid = new JID(bot.getUsername(), domain, bot.getResource());
            } catch (Exception e) {
                Log.debug("Unable to set botz JID", e);
            }
        }
        return botJid;
    }

    @Override
    public void destroyPlugin() {

        try {
            PropertyEventDispatcher.removeListener(this);
        } catch (Exception ex) {
            Log.debug("An exception occurred while trying to unload Chatbot PropertyListener.", ex);
        }
        try {
            MUCEventDispatcher.removeListener(this);
        } catch (Exception ex) {
            Log.debug("An exception occurred while trying to unload Chatbot MUCEventListener.", ex);
        }
        try {
            Presence presence = new Presence();
            presence.setStatus("Unavailable");
            presence.setTo(botJid);
            bot.sendPacket(presence);
        } catch (Exception e) {
            Log.debug("Failed set Presence to Online", e);
        }
        try {
            bot.logout();
        } catch (Exception e) {
            Log.debug("An exception occurred while trying to close the bot.", e);
        } finally {
            bot = null;
        }

        mucManager = null;
    }

    @Override
    public void initializePlugin(PluginManager manager, File pluginDirectory)
    {
        enabled = JiveGlobals.getBooleanProperty("chatbot.enabled", true);
        bot = new BotzConnection(new ChatBotPacketReceiver(this));
        Log.info("New BotzConnection has been initialized");

        try {
            // Create user and login
            Log.info("Trying to login");
            bot.login(Constants.CHATBOT_USERNAME, "Bot", true);
            Presence presence = new Presence();
            presence.setStatus("Online");
            presence.setTo(botJid);
            bot.sendPacket(presence);
            Log.info("Presence set to Online sent");

        } catch (Exception e) {
            Log.debug("Failed login", e);
        }

        try {
            IQ iq = new IQ();
            iq.setTo(domain);
            iq.setType(IQ.Type.set);

            Element child = iq.setChildElement("vCard", "vcard-temp");
            child.addElement("NICKNAME").setText(Constants.CHATBOT_NICKNAME);

            if (!StringUtils.isEmpty(Constants.CHATBOT_AVATAR_IMAGE)) {
                Element photo = child.addElement("PHOTO");
                photo.addElement("TYPE").setText("image/png");
                photo.addElement("BINVAL").setText(Constants.CHATBOT_AVATAR_IMAGE);
            }
            iq.setTo(botJid.toBareJID());
            bot.sendPacket(iq);
        } catch (Exception e) {
            Log.debug("Failed to set nickname", e);
        }
        try {
            Presence presence = new Presence();
            presence.setStatus("Online");
            presence.setTo(botJid);
            bot.sendPacket(presence);
        } catch (Exception e) {
            Log.debug("Failed set Presence to Online", e);
        }

//        if (XMPPServer.getInstance().getPluginManager().getPluginByName(MonitoringConstants.PLUGIN_NAME).isPresent()) {
//
//            Log.info("Monitoring plugin is present");
//
//            // Get handle on the Monitoring plugin
//            MonitoringPlugin plugin = (MonitoringPlugin) XMPPServer.getInstance().getPluginManager().getPluginByName(MonitoringConstants.PLUGIN_NAME).orElse(null);
//
//            /**
//             * Searches archived conversations. If conversation archiving is not enabled,
//             * this class does nothing. Searches may or may not include keyword searching. When
//             * keywords are used, the search is executed against the Lucene index. When keywords
//             * are not used, the search is database driven (e.g., "get all conversations between
//             * two users over the past year").
//             * */
//            if (plugin != null) {
//                Log.info("Get ArchiveSearcher() and ConversationManager()");
//                archiveSearcher = plugin.getArchiveSearcher();
//                conversationManager = plugin.getConversationManager();
//            }
//        }
        PropertyEventDispatcher.addListener(this);
        MUCEventDispatcher.addListener(this);
    }

    public void sendChatState(JID roomJid, ChatState state) {
        org.xmpp.packet.Message message = new org.xmpp.packet.Message();
        message.setType(org.xmpp.packet.Message.Type.chat);
        message.setTo(roomJid);
        message.addChildElement(state.name(), "http://jabber.org/protocol/chatstates");
        bot.sendPacket(message);
    }

    // PropertyListener
    @Override
    public void propertySet(String property, Map<String, Object> map) {
        if (property.startsWith("chatbot.")) {
            if (!property.equals("chatbot.enabled")) {
                nickName = JiveGlobals.getProperty("chatbot.alias", map.containsKey("chatbot.alias") ? (String) map.get("chatbot.alias") : Constants.CHATBOT_ALIAS_DEFAULT);
            }
            if (property.equals("chatbot.enabled")) {
                enabled = JiveGlobals.getBooleanProperty("chatbot.enabled", true);
                groupchatEnabled = JiveGlobals.getBooleanProperty("chatbot.groupchat.enabled", true);
                componentJid = JiveGlobals.getProperty("chatbot.componentjid", map.containsKey("chatbot.componentjid") ? (String) map.get("chatbot.componentjid") : Constants.COMPONENT_JID_DEFAULT);
            }

            Log.info("propertySet: gcEnabled {}", isGroupchatEnabled());

        }
    }

    @Override
    public void propertyDeleted(String s, Map<String, Object> map) {

    }

    @Override
    public void xmlPropertySet(String s, Map<String, Object> map) {

    }

    @Override
    public void xmlPropertyDeleted(String s, Map<String, Object> map) {

    }

    // MUCRoomListener
    public LinkedList<Message> updateCache(JID jid, LinkedList<Message> messages) {
        return cache.put(jid.asBareJID(), messages);
    }

    private boolean isMember(MUCRoom mucRoom) {
        return mucRoom.getMembers().stream().anyMatch(memberJID -> {
            return memberJID.equals(botJid) || memberJID.asBareJID().equals(botJid);
        });
    }

    @Override
    public void roomCreated(final long roomID, JID jid) {
        //updateCache(jid, getMessages(jid));

        final MultiUserChatService service = mucManager.getMultiUserChatService(jid);
        assert service != null;
        final MUCRoom mucRoom = service.getChatRoom(jid.getNode());
        assert mucRoom != null;

        if (!mucRoom.hasOccupant(getBotJid())) {
            Presence roomPresence = new Presence();
            roomPresence.setStatus("Online");
            if (mucRoom.isLocked()) {
                MUCOccupant owner = new MUCOccupant(mucRoom, nickName, Role.participant, Affiliation.owner, getBotJid(), roomPresence);
                try {
                    mucRoom.unlock(owner.getAffiliation());
                } catch (Exception e) {
                    Log.debug(String.format("Failed to unlock room %s using role %s\n", mucRoom, owner), e);
                }
            }
            Lock lock = service.getChatRoomLock(jid.getNode());

            if (!isMember(mucRoom)) {
                MUCOccupant adminRole = new MUCOccupant(mucRoom, nickName, Role.participant, Affiliation.admin, getBotJid(), roomPresence);
//                Log.info("RoomCreated MUCEventListener: {}", adminRole.toString());

                try {
                    lock.lock();
                    mucRoom.addMember(botJid, nickName, adminRole.getAffiliation());

                } catch (Exception e) {
                    Log.debug(String.format("Failed to add %s to %s using role %s\n", botJid, mucRoom, adminRole), e);
                } finally {
                    lock.unlock();
                    try {
                        sleep(100L);
                    } catch (InterruptedException e) {
                        Log.trace("Interrupted while waiting to unlock", e);
                    }
                }
            }

            try {
                lock.lock();
                mucRoom.joinRoom(nickName, null, null, getBotJid(), roomPresence);
            } catch (Exception e) {
                Log.debug(String.format("Member %s failed to join %s with presence %s\n", botJid, mucRoom, roomPresence), e);
            } finally {
                lock.unlock();
                try {
                    sleep(100L);
                } catch (InterruptedException e) {
                    Log.trace("Interrupted while waiting to unlock", e);
                }
            }

            // Log.info("Botz plugin has joined room %s !", mucRoom.getName());

            service.syncChatRoom(mucRoom);
        }
    }

    @Override
    public void roomDestroyed(final long roomID, JID jid) {
        cache.remove(jid.asBareJID());
    }

    @Override
    public void roomClearChatHistory(long roomId, JID jid) {

    }

    @Override
    public void occupantJoined(JID jid, JID jid1, String s) {

    }

    @Override
    public void occupantLeft(JID jid, JID jid1, String s) {

    }

    @Override
    public void occupantNickKicked(JID jid, String s) {

    }

    @Override
    public void nicknameChanged(JID roomJID, JID userJID, String oldNickname, String newNickname) {

    }

    @Override
    public void messageReceived(JID roomJID, JID userJID, String nickname, org.xmpp.packet.Message message) {
    }

    @Override
    public void privateMessageRecieved(JID toJID, JID fromJID, org.xmpp.packet.Message message) {
    }

    @Override
    public void roomSubjectChanged(JID roomJID, JID userJID, String newSubject) {

    }


//    private LinkedList<Message> getMessages(JID jid) {
//        LinkedList<Message> msgs = new LinkedList<Message>();
//        if (!StringUtils.isEmpty(chatModelSettings.getSystemPrompt())) {
//            Message systemPrompt = new Message(OllamaChatMessageRole.SYSTEM, new PromptBuilder().addLine(getChatModelSettings().getSystemPrompt()).build());
//            msgs.add(systemPrompt);
//        }
//        ArchiveSearch search = new ArchiveSearch();
//        search.setSortOrder(ArchiveSearch.SortOrder.ascending);
//        search.setRoom(jid);
//        search.setParticipants(botzJid);
//        Collection<Conversation> conversations = archiveSearcher.search(search);
//        LinkedList<Message> archivedMsgs = (conversations != null) ? conversations.stream()
//            .flatMap(conversation -> conversation.getMessages(conversationManager).stream())
//            .filter(message -> !StringUtils.isEmpty(message.getBody()))
//            .map(archivedMessage -> new Message(archivedMessage.getFromJID().asBareJID().equals(botzJid.asBareJID()) ? OllamaChatMessageRole.ASSISTANT : OllamaChatMessageRole.USER, archivedMessage.getBody()))
//            .collect(Collectors.toCollection(LinkedList::new))
//            : new LinkedList<Message>();
//        msgs.addAll(archivedMsgs);
//        return msgs;
//    }
//
//    public LinkedList<Message> getCachedMessages(JID jid) {
//        if (!cache.containsKey(jid.asBareJID())) {
//            updateCache(jid, getMessages(jid));
//        }
//        return cache.get(jid.asBareJID());
//    }

}

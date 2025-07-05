
/*
 * Copyright (C) 2016-2024 Ignite Realtime Foundation. All rights reserved.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.example.chatbot;

import org.dom4j.Element;
import org.dom4j.QName;
import org.jivesoftware.openfire.XMPPServer;
import org.jivesoftware.util.XMPPDateTimeFormat;
import org.xmpp.packet.JID;
import org.xmpp.packet.Message;
import org.xmpp.packet.Packet;
import org.xmpp.packet.PacketExtension;

import java.util.Date;
import java.util.Set;


/**
 * @author Christian Schudt
 * @author Guus der Kinderen, guus@goodbytes.nl
 * https://github.com/igniterealtime/Openfire/blob/main/xmppserver/src/main/java/org/jivesoftware/openfire/forward/Forwarded.java
 */
public class Forwarded extends PacketExtension {
    public Forwarded(Element copy, Date delay, JID delayFrom) {
        super("forwarded", "urn:xmpp:forward:0");
        populate(copy, delay, delayFrom);
    }
    public Forwarded(Message message, Date delay, JID delayFrom) {
        super("forwarded", "urn:xmpp:forward:0");

        Message copy = message.createCopy();
        populate(copy.getElement(), delay, delayFrom);
    }
    public Forwarded(Element copy) {
        super("forwarded", "urn:xmpp:forward:0");
        populate(copy, null, null);
    }
    public Forwarded(Message message) {
        super("forwarded", "urn:xmpp:forward:0");

        Message copy = message.createCopy();
        populate(copy.getElement(), null, null);
    }
    private void populate(Element copy, Date delay, JID delayFrom) {

        copy.setQName(QName.get("message", "jabber:client"));

        for (Object element : copy.elements()) {
            if (element instanceof Element) {
                Element el = (Element) element;
                // Only set the "jabber:client" namespace if the namespace is empty (otherwise the resulting xml would look like <body xmlns=""/>)
                if ("".equals(el.getNamespace().getStringValue())) {
                    el.setQName(QName.get(el.getName(), "jabber:client"));
                }
            }
        }
        if (delay != null) {
            Element delayInfo = element.addElement("delay", "urn:xmpp:delay");
            delayInfo.addAttribute("stamp", XMPPDateTimeFormat.format(delay));
            if (delayFrom != null) {
                // Set the Full JID as the "from" attribute
                delayInfo.addAttribute("from", delayFrom.toString());
            }
        }
        element.add(copy);
    }

    // package im.conversations.android.xmpp.model.forward;
//    public Message getMessage() {
//       return this.getExtension(Message.class);
//    }

}


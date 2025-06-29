[pool-6-thread-3] INFO org.jivesoftware.assistant.AssistantComponent - Received message:<message type="normal" from="assistant@localhost/Botz" to="assistant.localhost"><body>hi</body></message>
...
[pool-6-thread-3] INFO dev.langchain4j.http.client.log.LoggingHttpClient - HTTP request:
- method: POST
- url: http://localhost:11434/api/chat
- headers: [Content-Type: application/json]
- body: {
  "model" : "llama2",
  "messages" : [ {
    "role" : "system",
    "content" : "You are a friendly and helpful assistant.\nAnswer the questions as accurately as possible using the provided documents.\nIf you do not know the answer, say \"I don't know\".\n"
  }, {
    "role" : "user",
    "content" : "hi\n\nAnswer using the following information:\nBud1\u0000\u0000\u0010\u0000\u0000\u0000\b\u0000\u0000\u0000\u0010\u0000\u0000\u0000\u0000%\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u000......0\u0001@\n\nPortugal\tCRC Monsanto\tBATINA\nPortugal\tCRC Monsanto Alternative\tZANAGA\nRomanian\tCRC Baloteşti, Bucharest\tCRYSTAL\nSlovakia\tCRC Zvolen\tSUNBEAM\nSlovenia\tCRC Brnik\tSPIDER\nSpain\tCRC GCCC Canarias\tPAPAYO\nSpain\tCRC GRUCEMAC Torrejón Air Base\tPEGASO\nSpain\tCRC GRUNOMAC Zaragoza Air Base\tPOLAR\nSpain\tcollective call sign for air defense RADAR in Spain\tSAFARI\nSweden\tCRC Såtenäs\tBLUESHARK\nSweden\tCRC Hästveda\tCOBRA\nSweden\tCRC C2STRIC\tEAGLE\nSweden\tCRC Bålsta\tGRIZZLY\nSweden\tCRC C2STRIC\tMUSTANG\nSwitzerland\tCRC Dübendorf\tBATMAN\nTurkey\tCRC Turkey\tARAS\nTurkey\tCRC Turkey\tBULUT\nTurkey\tCRC Turkey\tCINI\nTurkey\tCRC Turkey\tEFE\nTurkey\tCRC Turkey\tGAZI\nTurkey\tCRC Turkey\tIRMAK\nTurkey\tCRC Turkey\tKALE\nTurkey\tCRC Turkey\tOVA\nTurkey\tCRC Turkey\tPOYRAZ\nTurkey\tCRC Turkey\tRUZGAR\nTurkey\tCRC Turkey\tSIMSEK\nTurkey\tCRC Turkey\tTUFAN\nTurkey\tCRC Turkey\tYAVUZ\nTurkey\tCRC Turkey\tYAYLA\nUnited Kingdom\tCRC Turkey\tYILDIZ\nUnited Kingdom\tCRC Scampton\tBLACKDOG\nUnited Kingdom\tMCRC Scampton\tCROWBAR\nUnited Kingdom\tRoyal Navy\tFREDDY\nUnited Kingdom\tCRC Boulmer\tHOTSPUR\nUnited Kingdom\tCRC Swanwick, RAF 78th Squadron\tLONEWOLF\n\nGreece\t8th Control and Report Post, Limnos\tTRITON\nGreece\tcollective call sign for air defense RADAR in Turkey - Greece and Italy\tTUGRIT Service\nHungary\tCRC (ICRP) Kecskemét Alt\tSANDMAN\nHungary\tCRC Veszprém\tSILVER SHARK\nIsland\tCRC Keflavik\tLOKI\nItaly\tCRC Licola\tBARCA\nItaly\tDACCC PR Poggio Renatico\tPIOPPO\nItaly\t606th Air Control Squadron, Aviano AB\tPOPLAR\nItaly\tCAOC Monte verde\tSASSO\nLatvia\tCRC Lielvarde\tAMBERLAND\nLithuania\tCRC Karmelava, Kaunas\tGALAXY\nLithuania\tRASCC Karmelava, Kaunas\tKLONDYKE\nLithuania\tCRC Karmelava, Kaunas\tSPACE\nLithuania\tCRC Karmelava, Kaunas\tSTAR\nNetherlands\tCRC Nieuw Milligen\tBANDBOX\nNetherlands\tCRC Nieuw Milligen Alt\tHIGHWAY\nNorway\tACU Mobile Air Control Unit, Ørland AirBase\tBRANDY\nNorway\tACU Mobile Air Control Unit, Ørland AirBase\tKLONDYKE\nNorway\tCRC Sørreisa Redundant, placed at Ørland AirBase\tOSBORNE\nNorway\tCRC Sørreisa\tVIPER\nPoland\tUnknown Ground Control Station\tACCENT\nPoland\tUnknown Ground Control Station\tCABIN\nPoland\tUnknown Ground Control Station\tNEMESIS\nPoland\tUnknown Ground Control Station\tPARK ARENA\nPoland\tUnknown Ground Control Station\tPEGAS\nPoland\tCRC Poland\tPINK DRAGON\nPoland\tUnknown Ground Control Station\tPLATON\nPoland\tCRC Bydgoszcz\tPOTTER COCK\nPoland\tCRC Warschau\tPOWER CITY\nPoland\tCRC Gardna\tPUNICH BELT"
  } ],
  "options" : {
    "stop" : [ ]
  },
  "stream" : false,
  "tools" : [ ]
}
...
Error occurred during initialization of VM
java.lang.InternalError: platform encoding not initialized
	at jdk.internal.util.SystemProps$Raw.platformProperties(java.base@21.0.7/Native Method)
	at jdk.internal.util.SystemProps$Raw.<init>(java.base@21.0.7/SystemProps.java:263)
	at jdk.internal.util.SystemProps.initProperties(java.base@21.0.7/SystemProps.java:67)
	at java.lang.System.initPhase1(java.base@21.0.7/System.java:2162)
...
...
...
[pool-6-thread-3] INFO dev.langchain4j.http.client.log.LoggingHttpClient - HTTP request:
- method: POST
- url: http://localhost:11434/api/chat
- headers: [Content-Type: application/json]
- body: {
  "model" : "llama2",
  "messages" : [ {
    "role" : "system",
    "content" : "You are a friendly and helpful assistant.\nAnswer the questions as accurately as possible using the provided documents.\nIf you do not know the answer, say \"I don't know\".\n"
  }, {
    "role" : "user",
    "content" : "which callsign has DCRC Holzdorf?\n\nAnswer using the following information:\nGermany\tERAP Daum\tPERLE\nGermany\tADCOM (administrative command) Uedem\tMINZE\nGermany\tSSZ (SystemSteuerungsZentral) Uedem\tDISBOUND\nGermany\tZLO (Zentrum LuftOperationen) Uedem\tQUATERBACK\nGermany\tUnknown Ground Station, Germany (Call from MAGIC 51 - Relay to LONESHIP)\tDARKLORD\nGermany\tTAC GCA Ansbach AAF\tFIREHAWK\nGermany\tCAOC Uedem\tLIMELIGHT\nGermany\tCRC Erndtebrück\tLONESHIP\nGermany\tDCRC Holzdorf\tRED HAWK\nGermany\tCRC Erndtebrück (I)ATT\tSLATE ROCK\nGermany\tCRC Schoenewalde\tSUNRISE\nGermany\tUnknown Ground Station, Germany (Call from MAGIC 51 to TIMBERWOLF)\tTIMBERWOLF\nGermany\tMCC Glucksburg\tWHITECASTLE\nGreece\t3rd Control and Report Post, Verno\tAPOLLON\nGreece\t1st Control and Report Post, Verno\tASTOR\nGreece\t1st ARS, Didymoteicho\tATLAS\nGreece\tCRC Pelion, Mount Pelion\tJOKER\nGreece\t4th Control and Report Post, Lefkas\tKASTOR\nGreece\tCRC Ziros, Crete\tKRONOS\nGreece\tCRC Parnis, Mount Parnitha\tMAMBO\nGreece\t9th Control and Report Post, Pelion\tMOUSA\nGreece\t11th Control and Report Post, Moustakos\tMYRTO\nGreece\t7th Control and Report Post, Skíros\tPATHI\nGreece\t2nd Control and Report Post, Ismaros\tPLOUTON\nGreece\tCRC Horiatis, Mount Chortiatis\tTOPSY\n\nPortugal\tCRC Monsanto\tBATINA\nPortugal\tCRC Monsanto Alternative\tZANAGA\nRomanian\tCRC Baloteşti, Bucharest\tCRYSTAL\nSlovakia\tCRC Zvolen\tSUNBEAM\nSlovenia\tCRC Brnik\tSPIDER\nSpain\tCRC GCCC Canarias\tPAPAYO\nSpain\tCRC GRUCEMAC Torrejón Air Base\tPEGASO\nSpain\tCRC GRUNOMAC Zaragoza Air Base\tPOLAR\nSpain\tcollective call sign for air defense RADAR in Spain\tSAFARI\nSweden\tCRC Såtenäs\tBLUESHARK\nSweden\tCRC Hästveda\tCOBRA\nSweden\tCRC C2STRIC\tEAGLE\nSweden\tCRC Bålsta\tGRIZZLY\nSweden\tCRC C2STRIC\tMUSTANG\nSwitzerland\tCRC Dübendorf\tBATMAN\nTurkey\tCRC Turkey\tARAS\nTurkey\tCRC Turkey\tBULUT\nTurkey\tCRC Turkey\tCINI\nTurkey\tCRC Turkey\tEFE\nTurkey\tCRC Turkey\tGAZI\nTurkey\tCRC Turkey\tIRMAK\nTurkey\tCRC Turkey\tKALE\nTurkey\tCRC Turkey\tOVA\nTurkey\tCRC Turkey\tPOYRAZ\nTurkey\tCRC Turkey\tRUZGAR\nTurkey\tCRC Turkey\tSIMSEK\nTurkey\tCRC Turkey\tTUFAN\nTurkey\tCRC Turkey\tYAVUZ\nTurkey\tCRC Turkey\tYAYLA\nUnited Kingdom\tCRC Turkey\tYILDIZ\nUnited Kingdom\tCRC Scampton\tBLACKDOG\nUnited Kingdom\tMCRC Scampton\tCROWBAR\nUnited Kingdom\tRoyal Navy\tFREDDY\nUnited Kingdom\tCRC Boulmer\tHOTSPUR\nUnited Kingdom\tCRC Swanwick, RAF 78th Squadron\tLONEWOLF\n\nGreece\t8th Control and Report Post, Limnos\tTRITON\nGreece\tcollective call sign for air defense RADAR in Turkey - Greece and Italy\tTUGRIT Service\nHungary\tCRC (ICRP) Kecskemét Alt\tSANDMAN\nHungary\tCRC Veszprém\tSILVER SHARK\nIsland\tCRC Keflavik\tLOKI\nItaly\tCRC Licola\tBARCA\nItaly\tDACCC PR Poggio Renatico\tPIOPPO\nItaly\t606th Air Control Squadron, Aviano AB\tPOPLAR\nItaly\tCAOC Monte verde\tSASSO\nLatvia\tCRC Lielvarde\tAMBERLAND\nLithuania\tCRC Karmelava, Kaunas\tGALAXY\nLithuania\tRASCC Karmelava, Kaunas\tKLONDYKE\nLithuania\tCRC Karmelava, Kaunas\tSPACE\nLithuania\tCRC Karmelava, Kaunas\tSTAR\nNetherlands\tCRC Nieuw Milligen\tBANDBOX\nNetherlands\tCRC Nieuw Milligen Alt\tHIGHWAY\nNorway\tACU Mobile Air Control Unit, Ørland AirBase\tBRANDY\nNorway\tACU Mobile Air Control Unit, Ørland AirBase\tKLONDYKE\nNorway\tCRC Sørreisa Redundant, placed at Ørland AirBase\tOSBORNE\nNorway\tCRC Sørreisa\tVIPER\nPoland\tUnknown Ground Control Station\tACCENT\nPoland\tUnknown Ground Control Station\tCABIN\nPoland\tUnknown Ground Control Station\tNEMESIS\nPoland\tUnknown Ground Control Station\tPARK ARENA\nPoland\tUnknown Ground Control Station\tPEGAS\nPoland\tCRC Poland\tPINK DRAGON\nPoland\tUnknown Ground Control Station\tPLATON\nPoland\tCRC Bydgoszcz\tPOTTER COCK\nPoland\tCRC Warschau\tPOWER CITY\nPoland\tCRC Gardna\tPUNICH BELT"
  } ],
  "options" : {
    "stop" : [ ]
  },
  "stream" : false,
  "tools" : [ ]
}

[pool-6-thread-3] INFO org.jivesoftware.assistant.AssistantComponent - ==================================================
[pool-6-thread-3] INFO org.jivesoftware.assistant.AssistantComponent - Assistant: Sure, I can help you with that! According to the documents provided, the callsign for DCRC Holzdorf is "RED HAWK".
[pool-6-thread-3] INFO org.jivesoftware.assistant.AssistantComponent - Prepare message reply
[pool-6-thread-3] INFO org.jivesoftware.assistant.AssistantComponent - Reply message:<message to="assistant@localhost/Botz" type="normal"><body>Sure, I can help you with that! According to the documents provided, the callsign for DCRC Holzdorf is "RED HAWK".</body></message>
[pool-6-thread-4] INFO org.jivesoftware.assistant.AssistantComponent - Received message:<message type="normal" from="assistant@localhost/Botz" to="assistant.localhost"><body>Sure, I can help you with that! According to the documents provided, the callsign for DCRC Holzdorf is "RED HAWK".</body></message>





Psi (admin@localhost)
<message to="test@conference.localhost/Assistant" type="chat" id="aaf6a">
<active xmlns="http://jabber.org/protocol/chatstates"/>
</message>

<message to="test@conference.localhost/Assistant" type="chat" id="aaf5a">
<body>which callsign has DCRC Holzdorf?</body>
<active xmlns="http://jabber.org/protocol/chatstates"/>
<request xmlns="urn:xmpp:receipts"/>
<nick xmlns="http://jabber.org/protocol/nick">admin</nick>
</message>

<message from="test@conference.localhost/Assistant" type="chat" to="admin@localhost/Michaels-MacBook-Air">
<composing xmlns="http://jabber.org/protocol/chatstates"/>
<stanza-id xmlns="urn:xmpp:sid:0" by="test@conference.localhost" id="10fa5ef5-e3b9-49b3-b137-c458490661e9"/>
<occupant-id xmlns="urn:xmpp:occupant-id:0" id="be8dd4b8b5d0ba0d44449f295970232bde6702a5"/>
<addresses xmlns="http://jabber.org/protocol/address">
<address jid="assistant@localhost/Botz" type="ofrom"/>
</addresses>
</message>

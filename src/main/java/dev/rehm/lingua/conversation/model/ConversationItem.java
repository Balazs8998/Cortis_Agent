package dev.rehm.lingua.conversation.model;

/* Sealed interface :

-sealed interface korlátozza a megengedett közvetlen altipusokat,
 ezáltal ellenőrzőtt típushierarchiát biztosít.

 -Lehetővé teszi a különböző típusok egységes kezelését
  közös vislekedés meghatározása nélkül is.

-A fordító ellenőrzi az egedélyezett altípusokat,
 valamint a teljes körü patter matching switch esetén az összes lehetséges típus kezelését

*/

public sealed interface ConversationItem permits LlmMessage, LlmToolCall {


}

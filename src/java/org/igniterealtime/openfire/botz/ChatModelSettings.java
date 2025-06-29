package org.igniterealtime.openfire.botz;

import lombok.Builder;
import lombok.Value;

@Builder
@Value
public class ChatModelSettings {
    @Builder.Default
    private String alias = Constants.CHATBOT_ALIAS_DEFAULT;

}

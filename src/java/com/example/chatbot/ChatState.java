package com.example.chatbot;

// XEP-0085: Chat State Notifications
//                 o (start)
//                 |
//                 |
// INACTIVE <--> ACTIVE <--> COMPOSING <--> PAUSED
//     |                                       |
//     |                                       |
//     +---<---<---<---<---<---<---<---<---<---+
public enum ChatState {
    /**
     * User is actively participating in the chat session.
     */
    active,
    /**
     * User is composing a message.
     */
    composing,
    /**
     * User had been composing but now has stopped.
     */
    paused,
    /**
     * User has not been actively participating in the chat session.
     */
    inactive,
    /**
     * User has effectively ended their participation in the chat session.
     */
    gone
}

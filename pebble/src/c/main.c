#include <pebble.h>

enum { KEY_QUERY=1, KEY_SELECT_RESULT=2, KEY_CANCEL=3, KEY_STATE=10,
       KEY_MESSAGE=11, KEY_RESULT_COUNT=12, KEY_RESULT_0=20 };
enum RemoteState { READY=0, SEARCHING=1, OPTIONS=2, PLAYING=3, ERROR=4 };

static Window *window;
static TextLayer *title_layer, *body_layer, *hint_layer;
static DictationSession *dictation;
static char dictation_text[256], message[128], results[3][96];
static uint8_t result_count, selected;
static enum RemoteState state = READY;

static void render(void) {
  if (state == OPTIONS && result_count) {
    static char option[128];
    snprintf(option, sizeof(option), "%u/%u\n%s", (unsigned)(selected + 1),
             (unsigned)result_count, results[selected]);
    text_layer_set_text(title_layer, "Elegir video");
    text_layer_set_text(body_layer, option);
    text_layer_set_text(hint_layer, "Arriba/abajo  OK");
    return;
  }
  text_layer_set_text(title_layer, state == SEARCHING ? "Buscando..." :
    state == PLAYING ? "En la TV" : state == ERROR ? "No salio" : "Voz al TV");
  text_layer_set_text(body_layer, message);
  text_layer_set_text(hint_layer, state == SEARCHING ? "Esperando al telefono" :
    state == PLAYING ? "OK: otra busqueda" : state == ERROR ? "OK: reintentar" : "OK: hablar");
}

static bool send_number(uint32_t key, uint8_t value) {
  DictionaryIterator *out;
  if (app_message_outbox_begin(&out) != APP_MSG_OK) return false;
  dict_write_uint8(out, key, value);
  return app_message_outbox_send() == APP_MSG_OK;
}

static bool send_query(const char *query) {
  DictionaryIterator *out;
  if (app_message_outbox_begin(&out) != APP_MSG_OK) return false;
  dict_write_cstring(out, KEY_QUERY, query);
  return app_message_outbox_send() == APP_MSG_OK;
}

static void dictation_callback(DictationSession *session,
    DictationSessionStatus status, char *transcription, void *context) {
  if (status == DictationSessionStatusSuccess && transcription) {
    snprintf(message, sizeof(message), "%s", transcription);
    state = SEARCHING;
    render();
    if (!send_query(transcription)) {
      state = ERROR;
      snprintf(message, sizeof(message), "No pude contactar al telefono");
      render();
    }
  } else if (status != DictationSessionStatusFailureTranscriptionRejected) {
    state = ERROR;
    snprintf(message, sizeof(message), "No entendi la voz (%d)", (int)status);
    render();
  }
}

static void select_click(ClickRecognizerRef recognizer, void *context) {
  if (state == OPTIONS && result_count) {
    if (send_number(KEY_SELECT_RESULT, selected)) {
      state = SEARCHING;
      snprintf(message, sizeof(message), "Abriendo %s", results[selected]);
      render();
    }
  } else {
    snprintf(message, sizeof(message), "Decime que queres ver");
    state = READY;
    render();
    dictation_session_start(dictation);
  }
}

static void up_click(ClickRecognizerRef recognizer, void *context) {
  if (state != OPTIONS || !result_count) return;
  selected = selected == 0 ? result_count - 1 : selected - 1;
  render();
}

static void down_click(ClickRecognizerRef recognizer, void *context) {
  if (state != OPTIONS || !result_count) return;
  selected = (selected + 1) % result_count;
  render();
}

static void click_config(void *context) {
  window_single_click_subscribe(BUTTON_ID_SELECT, select_click);
  window_single_click_subscribe(BUTTON_ID_UP, up_click);
  window_single_click_subscribe(BUTTON_ID_DOWN, down_click);
}

static void inbox_received(DictionaryIterator *iter, void *context) {
  Tuple *item = dict_find(iter, KEY_STATE);
  if (item) state = (enum RemoteState)item->value->uint8;
  item = dict_find(iter, KEY_MESSAGE);
  if (item) snprintf(message, sizeof(message), "%s", item->value->cstring);
  item = dict_find(iter, KEY_RESULT_COUNT);
  if (item) {
    result_count = item->value->uint8 > 3 ? 3 : item->value->uint8;
    selected = 0;
  }
  for (uint8_t i = 0; i < result_count; ++i) {
    item = dict_find(iter, KEY_RESULT_0 + i);
    if (item) snprintf(results[i], sizeof(results[i]), "%s", item->value->cstring);
  }
  render();
}

static void window_load(Window *unused) {
  Layer *root = window_get_root_layer(window);
  GRect bounds = layer_get_bounds(root);
  window_set_background_color(window, GColorBlack);
  title_layer = text_layer_create(GRect(6, 8, bounds.size.w - 12, 30));
  body_layer = text_layer_create(GRect(6, 40, bounds.size.w - 12, 94));
  hint_layer = text_layer_create(GRect(4, 139, bounds.size.w - 8, 25));
  TextLayer *layers[] = { title_layer, body_layer, hint_layer };
  for (unsigned i = 0; i < 3; ++i) {
    text_layer_set_background_color(layers[i], GColorClear);
    text_layer_set_text_color(layers[i], GColorWhite);
    text_layer_set_text_alignment(layers[i], GTextAlignmentCenter);
    layer_add_child(root, text_layer_get_layer(layers[i]));
  }
  text_layer_set_font(title_layer, fonts_get_system_font(FONT_KEY_GOTHIC_24_BOLD));
  text_layer_set_font(body_layer, fonts_get_system_font(FONT_KEY_GOTHIC_18));
  text_layer_set_font(hint_layer, fonts_get_system_font(FONT_KEY_GOTHIC_14));
  snprintf(message, sizeof(message), "Busca YouTube sin sacar el telefono");
  render();
}

static void window_unload(Window *unused) {
  text_layer_destroy(title_layer);
  text_layer_destroy(body_layer);
  text_layer_destroy(hint_layer);
}

int main(void) {
  window = window_create();
  window_set_click_config_provider(window, click_config);
  window_set_window_handlers(window, (WindowHandlers){ .load=window_load, .unload=window_unload });
  window_stack_push(window, true);
  dictation = dictation_session_create(sizeof(dictation_text), dictation_callback, NULL);
  dictation_session_enable_confirmation(dictation, true);
  app_message_register_inbox_received(inbox_received);
  app_message_open(512, 512);
  app_event_loop();
  dictation_session_destroy(dictation);
  window_destroy(window);
}

package io.beatmaps.playlist

import external.Axios
import external.generateConfig
import io.beatmaps.Config
import io.beatmaps.api.ActionResponse
import io.beatmaps.api.MapDetail
import io.beatmaps.api.PlaylistMapRequest
import io.beatmaps.common.PlaylistDifficulty
import io.beatmaps.index.beatmapInfo
import io.beatmaps.util.fcmemo
import react.Props
import react.RefObject
import react.dom.html.ReactHTML.a
import react.dom.html.ReactHTML.div
import react.dom.html.ReactHTML.i
import react.useState
import web.cssom.ClassName
import web.html.Audio

external interface PlaylistMapEditableProps : Props {
    var obj: MapDetail
    var audio: RefObject<Audio>
    var playlistKey: Int
    var difficulties: List<PlaylistDifficulty>?
    var removeMap: (() -> Unit)?
}

var playlistMapEditable = fcmemo<PlaylistMapEditableProps>("playlistMapEditable") { props ->
    val (selected, setSelected) = useState(props.difficulties.orEmpty())
    val (pending, setPending) = useState(selected)
    val (saving, setSaving) = useState(false)
    val (editing, setEditing) = useState(false)

    fun toggleDifficulty(difficulty: PlaylistDifficulty) {
        if (saving) return

        setPending(
            if (difficulty in pending) {
                pending - difficulty
            } else {
                pending + difficulty
            }
        )
    }

    fun saveDifficulties() {
        if (saving) return

        if (pending.toSet() == selected.toSet()) {
            setEditing(false)
            return
        }

        setSaving(true)

        Axios.post<ActionResponse>(
            "${Config.apibase}/playlists/id/${props.playlistKey}/add",
            PlaylistMapRequest(
                props.obj.id,
                difficulties = pending
            ),
            generateConfig<PlaylistMapRequest, ActionResponse>()
        ).then { response ->
            if (response.data.success) {
                setSelected(pending)
                setEditing(false)
            } else {
                console.error("Failed to update playlist difficulties", response.data)
            }
            setSaving(false)
        }.catch {
            console.error("Failed to update playlist difficulties", it)
            setSaving(false)
        }
    }

    fun remove() {
        Axios.post<String>(
            "${Config.apibase}/playlists/id/${props.playlistKey}/add",
            PlaylistMapRequest(props.obj.id, false),
            generateConfig<PlaylistMapRequest, String>()
        )
        props.removeMap?.invoke()
    }

    div {
        className = ClassName("playlist-map")
        i {
            className = ClassName("fas fa-grip-lines-vertical")
        }
        beatmapInfo {
            obj = props.obj
            version = props.obj.publishedVersion()
            audio = props.audio
            selectedDifficulties = if (editing) pending else selected
            editingDifficulties = editing

            onToggleDifficulty = if (editing && !saving) {
                { difficulty -> toggleDifficulty(difficulty) }
            } else {
                null
            }

            onEditDifficulties = {
                if (!saving) {
                    if (editing) {
                        saveDifficulties()
                    } else {
                        setPending(selected)
                        setEditing(true)
                    }
                }
            }
        }

        div {
            className = ClassName("delete")
            a {
                href = "#"
                className = ClassName("btn btn-danger")
                onClick = {
                    it.preventDefault()
                    remove()
                }
                val title = "Remove from playlist"
                this.title = title
                ariaLabel = title
                i {
                    className = ClassName("fa fa-times")
                }
            }
        }
    }
}

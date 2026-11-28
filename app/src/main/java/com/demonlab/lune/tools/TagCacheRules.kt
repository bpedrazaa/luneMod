package com.demonlab.lune.tools

import com.demonlab.lune.data.FileTagCache

/**
 * A cached row answers a pending read only when the reader is current and the
 * row still describes the file. A file that changed after its row was written
 * is read again, so an edit made outside the app lands.
 */
internal fun FileTagCache.answers(pending: PendingTag): Boolean =
    epoch == MusicProvider.TAG_CACHE_VERSION &&
        fileSize == pending.fileSize &&
        lastModified == pending.lastModified

/** Pending files that still need a read, dropping the ones a row answers. */
internal fun List<PendingTag>.stillUnread(rowsByPath: Map<String, FileTagCache>): List<PendingTag> =
    filterNot { pending -> rowsByPath[pending.path]?.answers(pending) == true }

/**
 * The row to store when the reader produced nothing. A row that still matches
 * the file keeps its values across a reader bump; a row for a changed file is
 * replaced, so a format the readers reject is not opened on every sync.
 */
internal fun blankTagRow(pending: PendingTag, existing: FileTagCache?): FileTagCache =
    if (existing != null && existing.fileSize == pending.fileSize && existing.lastModified == pending.lastModified) {
        existing.copy(epoch = MusicProvider.TAG_CACHE_VERSION)
    } else {
        FileTagCache(
            path = pending.path,
            fileSize = pending.fileSize,
            lastModified = pending.lastModified,
            epoch = MusicProvider.TAG_CACHE_VERSION
        )
    }
